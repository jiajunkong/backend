package com.max.hotel;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 后台管理：统计 / 订单审核 / 房型维护 / 用户列表 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private static final Set<String> ALLOWED_STATUS =
            Set.of("待确认", "已确认", "已入住", "已完成", "已取消");

    private final AuthService auth;
    private final ContentService content;
    private final BookingRepository bookings;
    private final JdbcTemplate jdbc;

    public AdminController(AuthService auth, ContentService content,
                           BookingRepository bookings, JdbcTemplate jdbc) {
        this.auth = auth;
        this.content = content;
        this.bookings = bookings;
        this.jdbc = jdbc;
    }

    public static class StatusRequest {
        public String status;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("orders", jdbc.queryForObject("SELECT COUNT(*) FROM booking", Integer.class));
        m.put("pending", jdbc.queryForObject(
                "SELECT COUNT(*) FROM booking WHERE status = '待确认'", Integer.class));
        BigDecimal revenue = jdbc.queryForObject(
                "SELECT COALESCE(SUM(total),0) FROM booking WHERE status <> '已取消'", BigDecimal.class);
        m.put("revenue", revenue);
        m.put("users", jdbc.queryForObject("SELECT COUNT(*) FROM `user`", Integer.class));
        m.put("rooms", jdbc.queryForObject("SELECT COUNT(*) FROM room", Integer.class));
        m.put("bookings", jdbc.queryForObject("SELECT COUNT(*) FROM booking", Integer.class));
        return m;
    }

    @GetMapping("/bookings")
    public List<Booking> allBookings(
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);
        return bookings.findAll(null);
    }

    @PostMapping("/bookings/{orderNo}/status")
    public ResponseEntity<Map<String, Object>> changeStatus(
            @PathVariable String orderNo,
            @RequestBody StatusRequest req,
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {

        auth.requireAdmin(a, x);

        if (req == null || req.status == null || !ALLOWED_STATUS.contains(req.status)) {
            throw new IllegalArgumentException("状态只能是：" + String.join(" / ", ALLOWED_STATUS));
        }
        int n = bookings.updateStatus(orderNo, req.status);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", n > 0);
        body.put("message", n > 0 ? "状态已更新为" + req.status : "订单不存在");
        return ResponseEntity.ok(body);
    }

    @GetMapping("/rooms")
    public List<Room> allRooms(
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);
        return content.listAllRooms();
    }

    @PostMapping("/rooms")
    public Room saveRoom(
            @RequestBody Room room,
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);
        return content.saveRoom(room);
    }

    @DeleteMapping("/rooms/{id}")
    public Map<String, Object> deleteRoom(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);
        boolean ok = content.deleteRoom(id);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", ok);
        body.put("message", ok ? "已删除" : "房型不存在");
        return body;
    }

    @GetMapping("/users")
    public List<User> users(
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);
        return auth.listAll();
    }

    /* ---------- 餐饮管理 ---------- */
    @GetMapping("/dishes")
    public List<Dish> dishes(
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);
        return content.listAllDishes();
    }

    @PostMapping("/dishes")
    public Dish saveDish(
            @RequestBody Dish dish,
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);
        return content.saveDish(dish);
    }

    @DeleteMapping("/dishes/{id}")
    public Map<String, Object> deleteDish(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);
        boolean ok = content.deleteDish(id);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", ok);
        body.put("message", ok ? "已删除" : "菜品不存在");
        return body;
    }

    /* ---------- 娱乐管理 ---------- */
    @GetMapping("/activities")
    public List<Activity> activities(
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);
        return content.listAllActivities();
    }

    @PostMapping("/activities")
    public Activity saveActivity(
            @RequestBody Activity activity,
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);
        return content.saveActivity(activity);
    }

    @DeleteMapping("/activities/{id}")
    public Map<String, Object> deleteActivity(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        auth.requireAdmin(a, x);
        boolean ok = content.deleteActivity(id);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", ok);
        body.put("message", ok ? "已删除" : "活动不存在");
        return body;
    }
}
