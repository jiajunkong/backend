package com.max.hotel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * 预订订单数据访问层（JdbcTemplate，不依赖 MyBatis）
 */
@Repository
public class BookingRepository {

    private final JdbcTemplate jdbc;

    public BookingRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Booking> MAPPER = (rs, rowNum) -> {
        Booking b = new Booking();
        b.id = rs.getLong("id");
        b.no = rs.getString("order_no");
        b.userId = (Long) rs.getObject("user_id");
        b.item = rs.getString("item");
        b.unit = rs.getString("unit");
        b.price = rs.getBigDecimal("price");
        b.qty = rs.getInt("qty");
        b.nights = rs.getInt("nights");
        b.checkin = rs.getObject("checkin", LocalDate.class);
        b.checkout = rs.getObject("checkout", LocalDate.class);
        b.total = rs.getBigDecimal("total");
        b.name = rs.getString("name");
        b.phone = rs.getString("phone");
        b.note = rs.getString("note");
        b.status = rs.getString("status");
        b.createdAt = rs.getTimestamp("created_at") == null ? null
                : rs.getTimestamp("created_at").toLocalDateTime();
        return b;
    };

    /** phone 为空返回全部，按创建时间倒序 */
    public List<Booking> findAll(String phone) {
        if (phone == null || phone.isBlank()) {
            return jdbc.query("SELECT * FROM booking ORDER BY created_at DESC, id DESC", MAPPER);
        }
        return jdbc.query(
                "SELECT * FROM booking WHERE phone = ? ORDER BY created_at DESC, id DESC",
                MAPPER, phone);
    }

    /** 某个用户的订单 */
    public List<Booking> findByUser(Long userId) {
        return jdbc.query(
                "SELECT * FROM booking WHERE user_id = ? ORDER BY created_at DESC, id DESC",
                MAPPER, userId);
    }

    public Booking findByNo(String orderNo) {
        List<Booking> list = jdbc.query("SELECT * FROM booking WHERE order_no = ?", MAPPER, orderNo);
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean existsByNo(String orderNo) {
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM booking WHERE order_no = ?", Integer.class, orderNo);
        return n != null && n > 0;
    }

    public void insert(Booking b) {
        jdbc.update("""
                INSERT INTO booking
                    (order_no, user_id, item, unit, price, qty, nights, checkin, checkout,
                     total, name, phone, note, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                b.no, b.userId, b.item, b.unit, b.price, b.qty, b.nights,
                b.checkin == null ? null : java.sql.Date.valueOf(b.checkin),
                b.checkout == null ? null : java.sql.Date.valueOf(b.checkout),
                b.total, b.name, b.phone,
                (b.note == null || b.note.isBlank()) ? null : b.note,
                b.status);
    }

    /** 取消订单（只允许从非已完成/非已取消状态取消） */
    public int cancel(String orderNo) {
        return jdbc.update(
                "UPDATE booking SET status = '已取消' WHERE order_no = ? AND status NOT IN ('已取消','已完成')",
                orderNo);
    }

    /** 后台改状态 */
    public int updateStatus(String orderNo, String status) {
        return jdbc.update("UPDATE booking SET status = ? WHERE order_no = ?", status, orderNo);
    }

    public int countAll() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM booking", Integer.class);
        return n == null ? 0 : n;
    }

    public BigDecimal sumTotal() {
        BigDecimal v = jdbc.queryForObject(
                "SELECT COALESCE(SUM(total), 0) FROM booking WHERE status <> '已取消'", BigDecimal.class);
        return v == null ? BigDecimal.ZERO : v;
    }
}
