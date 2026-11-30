package com.max.hotel;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

/** 房型 / 菜品 / 活动 的读取与后台维护 */
@Service
public class ContentService {

    private final JdbcTemplate jdbc;

    public ContentService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Room> ROOM_MAPPER = (rs, i) -> {
        Room r = new Room();
        r.id = rs.getLong("id");
        r.name = rs.getString("name");
        r.price = rs.getBigDecimal("price");
        r.area = (Integer) rs.getObject("area");
        r.bed = rs.getString("bed");
        r.capacity = (Integer) rs.getObject("capacity");
        r.description = rs.getString("description");
        r.image = rs.getString("image");
        r.tags = rs.getString("tags");
        r.sort = rs.getInt("sort");
        r.status = rs.getInt("status");
        return r;
    };

    private static final RowMapper<Dish> DISH_MAPPER = (rs, i) -> {
        Dish d = new Dish();
        d.id = rs.getLong("id");
        d.name = rs.getString("name");
        d.price = rs.getBigDecimal("price");
        d.description = rs.getString("description");
        d.image = rs.getString("image");
        d.category = rs.getString("category");
        d.sort = rs.getInt("sort");
        d.status = rs.getInt("status");
        return d;
    };

    private static final RowMapper<Activity> ACT_MAPPER = (rs, i) -> {
        Activity a = new Activity();
        a.id = rs.getLong("id");
        a.title = rs.getString("title");
        a.description = rs.getString("description");
        a.image = rs.getString("image");
        a.timeText = rs.getString("time_text");
        a.sort = rs.getInt("sort");
        a.status = rs.getInt("status");
        return a;
    };

    /* ---------- 前台 ---------- */
    public List<Room> listRooms() {
        return jdbc.query("SELECT * FROM room WHERE status = 1 ORDER BY sort, id", ROOM_MAPPER);
    }

    public List<Dish> listDishes() {
        return jdbc.query("SELECT * FROM dish WHERE status = 1 ORDER BY sort, id", DISH_MAPPER);
    }

    public List<Activity> listActivities() {
        return jdbc.query("SELECT * FROM activity WHERE status = 1 ORDER BY sort, id", ACT_MAPPER);
    }

    /* ---------- 后台：房型维护 ---------- */
    public List<Room> listAllRooms() {
        return jdbc.query("SELECT * FROM room ORDER BY sort, id", ROOM_MAPPER);
    }

    public Room saveRoom(Room r) {
        if (r.name == null || r.name.isBlank()) {
            throw new IllegalArgumentException("房型名称不能为空");
        }
        if (r.price == null || r.price.signum() <= 0) {
            throw new IllegalArgumentException("价格必须大于 0");
        }

        if (r.id == null) {
            jdbc.update("INSERT INTO room (name, price, area, bed, capacity, description, image, tags, sort, status) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    r.name.trim(), r.price, r.area, r.bed, r.capacity, r.description, r.image, r.tags,
                    r.sort == null ? 0 : r.sort, r.status == null ? 1 : r.status);
            Long id = jdbc.queryForObject("SELECT MAX(id) FROM room", Long.class);
            return jdbc.queryForObject("SELECT * FROM room WHERE id = ?", ROOM_MAPPER, id);
        }

        jdbc.update("UPDATE room SET name=?, price=?, area=?, bed=?, capacity=?, description=?, image=?, tags=?, sort=?, status=? "
                        + "WHERE id=?",
                r.name.trim(), r.price, r.area, r.bed, r.capacity, r.description, r.image, r.tags,
                r.sort == null ? 0 : r.sort, r.status == null ? 1 : r.status, r.id);
        return jdbc.queryForObject("SELECT * FROM room WHERE id = ?", ROOM_MAPPER, r.id);
    }

    public boolean deleteRoom(Long id) {
        return jdbc.update("DELETE FROM room WHERE id = ?", id) > 0;
    }

    /* ---------- 后台：菜品维护 ---------- */
    public List<Dish> listAllDishes() {
        return jdbc.query("SELECT * FROM dish ORDER BY sort, id", DISH_MAPPER);
    }

    public Dish saveDish(Dish d) {
        if (d.name == null || d.name.isBlank()) {
            throw new IllegalArgumentException("菜品名称不能为空");
        }
        if (d.price == null || d.price.signum() <= 0) {
            throw new IllegalArgumentException("价格必须大于 0");
        }

        if (d.id == null) {
            jdbc.update("INSERT INTO dish (name, price, description, image, category, sort, status) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    d.name.trim(), d.price, d.description, d.image, d.category,
                    d.sort == null ? 0 : d.sort, d.status == null ? 1 : d.status);
            Long id = jdbc.queryForObject("SELECT MAX(id) FROM dish", Long.class);
            return jdbc.queryForObject("SELECT * FROM dish WHERE id = ?", DISH_MAPPER, id);
        }

        jdbc.update("UPDATE dish SET name=?, price=?, description=?, image=?, category=?, sort=?, status=? WHERE id=?",
                d.name.trim(), d.price, d.description, d.image, d.category,
                d.sort == null ? 0 : d.sort, d.status == null ? 1 : d.status, d.id);
        return jdbc.queryForObject("SELECT * FROM dish WHERE id = ?", DISH_MAPPER, d.id);
    }

    public boolean deleteDish(Long id) {
        return jdbc.update("DELETE FROM dish WHERE id = ?", id) > 0;
    }

    /* ---------- 后台：娱乐活动维护 ---------- */
    public List<Activity> listAllActivities() {
        return jdbc.query("SELECT * FROM activity ORDER BY sort, id", ACT_MAPPER);
    }

    public Activity saveActivity(Activity a) {
        if (a.title == null || a.title.isBlank()) {
            throw new IllegalArgumentException("活动名称不能为空");
        }

        if (a.id == null) {
            jdbc.update("INSERT INTO activity (title, description, image, time_text, sort, status) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    a.title.trim(), a.description, a.image, a.timeText,
                    a.sort == null ? 0 : a.sort, a.status == null ? 1 : a.status);
            Long id = jdbc.queryForObject("SELECT MAX(id) FROM activity", Long.class);
            return jdbc.queryForObject("SELECT * FROM activity WHERE id = ?", ACT_MAPPER, id);
        }

        jdbc.update("UPDATE activity SET title=?, description=?, image=?, time_text=?, sort=?, status=? WHERE id=?",
                a.title.trim(), a.description, a.image, a.timeText,
                a.sort == null ? 0 : a.sort, a.status == null ? 1 : a.status, a.id);
        return jdbc.queryForObject("SELECT * FROM activity WHERE id = ?", ACT_MAPPER, a.id);
    }

    public boolean deleteActivity(Long id) {
        return jdbc.update("DELETE FROM activity WHERE id = ?", id) > 0;
    }
}
