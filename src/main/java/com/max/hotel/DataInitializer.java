package com.max.hotel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 启动时灌入演示数据（幂等：表里已有数据就跳过）
 * 管理员账号：admin / admin123
 * 演示用户  ：user  / user123
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final JdbcTemplate jdbc;
    private final AuthService auth;

    public DataInitializer(JdbcTemplate jdbc, AuthService auth) {
        this.jdbc = jdbc;
        this.auth = auth;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedRooms();
        seedDishes();
        seedActivities();
    }

    private void seedUsers() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM `user`", Integer.class);
        if (n != null && n > 0) return;

        createUser("admin", "admin123", "管理员", "13800000000", "ADMIN", 0);
        createUser("user", "user123", "张先生", "13800138000", "USER", 1200);
        log.info("已初始化演示账号：admin/admin123（管理员）、user/user123（普通用户）");
    }

    private void createUser(String username, String password, String nickname, String phone, String role, int points) {
        String salt = PasswordUtil.newSalt();
        jdbc.update("INSERT INTO `user` (username, password_hash, salt, nickname, phone, role, points) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                username, PasswordUtil.hash(password, salt), salt, nickname, phone, role, points);
    }

    private void seedRooms() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM room", Integer.class);
        if (n != null && n > 0) return;

        insert("INSERT INTO room (name, price, area, bed, capacity, description, image, tags, sort, status) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,1)",
                "标准间", 200, 32, "1.8m 大床 / 双床", 2,
                "城景客房，配独立卫浴、55 寸电视与全屋无线网络，适合单人出行或双人短住。",
                "images/offer-1.jpg", "城景,无线网络,独立卫浴", 1);

        insert("INSERT INTO room (name, price, area, bed, capacity, description, image, tags, sort, status) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,1)",
                "豪华间", 500, 45, "2.0m 大床", 2,
                "海景客房，落地窗直面海湾，带独立观景阳台、浴缸与胶囊咖啡机，适合情侣与家庭度假。",
                "images/offer-2.jpg", "海景,观景阳台,浴缸", 2);

        insert("INSERT INTO room (name, price, area, bed, capacity, description, image, tags, sort, status) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,1)",
                "高级间", 900, 68, "2.0m 大床", 3,
                "行政套房，客厅与卧室独立分区，含行政酒廊礼遇、双人下午茶与延迟退房至 14:00。",
                "images/offer-3.jpg", "行政酒廊,客厅,延迟退房", 3);

        log.info("已初始化 3 个房型");
    }

    private void seedDishes() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM dish", Integer.class);
        if (n != null && n > 0) return;

        insert("INSERT INTO dish (name, price, description, image, category, sort, status) VALUES (?,?,?,?,?,?,1)",
                "精致西式套餐", 200,
                "从前菜到甜点，每一道菜品都由主厨精心设计，搭配精选食材，带来纯正的西式用餐体验。",
                "images/offer-1.jpg", "西餐", 1);

        insert("INSERT INTO dish (name, price, description, image, category, sort, status) VALUES (?,?,?,?,?,?,1)",
                "海鲜盛宴", 500,
                "汇聚当日新鲜海产，以多种烹饪方式呈现海洋的鲜美，是海鲜爱好者的不二之选。",
                "images/offer-2.jpg", "海鲜", 2);

        insert("INSERT INTO dish (name, price, description, image, category, sort, status) VALUES (?,?,?,?,?,?,1)",
                "私人定制晚宴", 900,
                "为您的特别时刻量身打造专属菜单与用餐环境，尊享私密而难忘的美食时光。",
                "images/offer-3.jpg", "定制", 3);

        log.info("已初始化 3 个餐饮项目");
    }

    private void seedActivities() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM activity", Integer.class);
        if (n != null && n > 0) return;

        insert("INSERT INTO activity (title, description, image, time_text, sort, status) VALUES (?,?,?,?,?,1)",
                "无边泳池与水上乐园", "25 米恒温无边泳池面向海湾，另设儿童戏水区与日光躺椅，全天开放。",
                "images/service-1.jpg", "每日 07:00 - 22:00", 1);

        insert("INSERT INTO activity (title, description, image, time_text, sort, status) VALUES (?,?,?,?,?,1)",
                "健身中心与网球场", "配备有氧、力量训练器械与专业教练，室外网球场可提前预约。",
                "images/service-2.jpg", "每日 06:00 - 23:00", 2);

        insert("INSERT INTO activity (title, description, image, time_text, sort, status) VALUES (?,?,?,?,?,1)",
                "SPA 与养生中心", "提供中式推拿、芳香精油护理与桑拿，建议提前一天预约。",
                "images/service-3.jpg", "每日 10:00 - 21:00", 3);

        log.info("已初始化 3 个娱乐项目");
    }

    private void insert(String sql, Object... args) {
        jdbc.update(sql, args);
    }
}
