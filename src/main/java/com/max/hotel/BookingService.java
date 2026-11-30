package com.max.hotel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

/**
 * 预订业务逻辑：校验 → 算价 → 生成订单号 → 落库
 * 单价以服务端为准，前端传的价格不采信。
 *
 * 可预订项目分三类：房型（按晚）、餐饮（按份）、娱乐活动（按人）
 */
@Service
public class BookingService {

    /** 可预订项目定义 */
    public record ItemDef(String name, BigDecimal price, String unit, String category) {}

    public static final Map<String, ItemDef> ITEMS = new LinkedHashMap<>();

    static {
        ITEMS.put("标准间", new ItemDef("标准间", new BigDecimal("200"), "晚", "房型"));
        ITEMS.put("豪华间", new ItemDef("豪华间", new BigDecimal("500"), "晚", "房型"));
        ITEMS.put("高级间", new ItemDef("高级间", new BigDecimal("900"), "晚", "房型"));

        ITEMS.put("精致西式套餐", new ItemDef("精致西式套餐", new BigDecimal("200"), "份", "餐饮"));
        ITEMS.put("海鲜盛宴", new ItemDef("海鲜盛宴", new BigDecimal("500"), "份", "餐饮"));
        ITEMS.put("私人定制晚宴", new ItemDef("私人定制晚宴", new BigDecimal("900"), "份", "餐饮"));

        ITEMS.put("无边泳池与水上乐园", new ItemDef("无边泳池与水上乐园", new BigDecimal("80"), "人", "娱乐"));
        ITEMS.put("健身中心与网球场", new ItemDef("健身中心与网球场", new BigDecimal("60"), "人", "娱乐"));
        ITEMS.put("SPA 与养生中心", new ItemDef("SPA 与养生中心", new BigDecimal("380"), "人", "娱乐"));
    }

    private final BookingRepository repo;

    public BookingService(BookingRepository repo) {
        this.repo = repo;
    }

    public List<Booking> list(String phone) {
        return repo.findAll(phone);
    }

    public List<Booking> listMine(Long userId) {
        return repo.findByUser(userId);
    }

    public Booking create(BookingRequest req, Long userId) {
        if (req == null) {
            throw new IllegalArgumentException("请求体不能为空");
        }

        String item = trim(req.item);
        ItemDef def = ITEMS.get(item);
        if (def == null) {
            throw new IllegalArgumentException("预订项目不存在：" + item);
        }

        boolean isStay = "晚".equals(def.unit());

        int qty = req.qty == null ? 1 : req.qty;
        if (qty < 1 || qty > 20) {
            throw new IllegalArgumentException("数量必须在 1-20 之间");
        }

        String name = trim(req.name);
        if (name.length() < 2) {
            throw new IllegalArgumentException("姓名至少 2 个字");
        }

        String phone = trim(req.phone);
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            throw new IllegalArgumentException("请输入正确的 11 位手机号");
        }

        LocalDate checkin = req.checkin;
        LocalDate checkout = req.checkout;
        int nights = 0;
        BigDecimal total;

        if (isStay) {
            if (checkin == null || checkout == null) {
                throw new IllegalArgumentException("入住和退房日期不能为空");
            }
            if (checkin.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("入住日期不能早于今天");
            }
            nights = (int) ChronoUnit.DAYS.between(checkin, checkout);
            if (nights <= 0) {
                throw new IllegalArgumentException("退房日期必须晚于入住日期");
            }
            total = def.price().multiply(BigDecimal.valueOf((long) qty * nights));
        } else {
            if (checkin != null && checkout != null && checkout.isBefore(checkin)) {
                throw new IllegalArgumentException("结束日期不能早于使用日期");
            }
            total = def.price().multiply(BigDecimal.valueOf(qty));
        }

        Booking b = new Booking();
        b.no = nextOrderNo();
        b.userId = userId;
        b.item = item;
        b.unit = def.unit();
        b.price = def.price();
        b.qty = qty;
        b.nights = nights;
        b.checkin = checkin;
        b.checkout = checkout;
        b.total = total;
        b.name = name;
        b.phone = phone;
        b.note = trim(req.note);
        b.status = "待确认";

        repo.insert(b);
        return repo.findByNo(b.no);
    }

    /** 取消订单：返回 false 表示订单不存在或已完成 */
    public boolean cancel(String orderNo) {
        if (repo.findByNo(orderNo) == null) {
            return false;
        }
        return repo.cancel(orderNo) > 0;
    }

    /** 价目表（供前端/后台展示） */
    public List<Map<String, Object>> itemList() {
        List<Map<String, Object>> list = new ArrayList<>();
        ITEMS.forEach((key, def) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("item", key);
            m.put("price", def.price());
            m.put("unit", def.unit());
            m.put("category", def.category());
            list.add(m);
        });
        return list;
    }

    /** 订单号：MAX + 年月日 + 4 位随机，重复则重试 */
    private String nextOrderNo() {
        LocalDate d = LocalDate.now();
        String prefix = "MAX" + d.getYear()
                + String.format("%02d", d.getMonthValue())
                + String.format("%02d", d.getDayOfMonth());
        for (int i = 0; i < 20; i++) {
            String no = prefix + ThreadLocalRandom.current().nextInt(1000, 10000);
            if (!repo.existsByNo(no)) {
                return no;
            }
        }
        throw new IllegalStateException("订单号生成失败，请重试");
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
