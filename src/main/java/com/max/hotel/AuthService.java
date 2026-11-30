package com.max.hotel;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

/**
 * 账号与登录态
 * 登录成功后发一个随机 token，存在内存里（课程项目够用，重启失效）
 */
@Service
public class AuthService {

    public static final class Token {
        public final Long userId;
        public final String role;
        public final LocalDateTime expiresAt;

        Token(Long userId, String role, LocalDateTime expiresAt) {
            this.userId = userId;
            this.role = role;
            this.expiresAt = expiresAt;
        }
    }

    private static final int TOKEN_HOURS = 12;

    private final JdbcTemplate jdbc;
    private final Map<String, Token> tokens = new ConcurrentHashMap<>();

    public AuthService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<User> MAPPER = (rs, i) -> {
        User u = new User();
        u.id = rs.getLong("id");
        u.username = rs.getString("username");
        u.passwordHash = rs.getString("password_hash");
        u.salt = rs.getString("salt");
        u.nickname = rs.getString("nickname");
        u.phone = rs.getString("phone");
        u.role = rs.getString("role");
        u.points = rs.getInt("points");
        u.createdAt = rs.getTimestamp("created_at") == null ? null
                : rs.getTimestamp("created_at").toLocalDateTime();
        return u;
    };

    public User findByUsername(String username) {
        List<User> list = jdbc.query("SELECT * FROM `user` WHERE username = ?", MAPPER, username);
        return list.isEmpty() ? null : list.get(0);
    }

    public User findById(Long id) {
        List<User> list = jdbc.query("SELECT * FROM `user` WHERE id = ?", MAPPER, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<User> listAll() {
        return jdbc.query("SELECT * FROM `user` ORDER BY id", MAPPER);
    }

    public User register(String username, String password, String nickname, String phone) {
        String u = trim(username);
        String p = password == null ? "" : password;

        if (u.length() < 3 || u.length() > 20) {
            throw new IllegalArgumentException("用户名长度需在 3-20 个字符之间");
        }
        if (p.length() < 6) {
            throw new IllegalArgumentException("密码至少 6 位");
        }
        if (findByUsername(u) != null) {
            throw new IllegalArgumentException("用户名已被占用");
        }
        if (phone != null && !phone.isBlank() && !phone.matches("^1[3-9]\\d{9}$")) {
            throw new IllegalArgumentException("手机号格式不正确");
        }

        String salt = PasswordUtil.newSalt();
        String hash = PasswordUtil.hash(p, salt);
        String nick = (nickname == null || nickname.isBlank()) ? u : trim(nickname);

        jdbc.update("INSERT INTO `user` (username, password_hash, salt, nickname, phone, role, points) "
                + "VALUES (?, ?, ?, ?, ?, 'USER', 0)",
                u, hash, salt, nick, phone == null || phone.isBlank() ? null : trim(phone));

        return findByUsername(u);
    }

    public User login(String username, String password) {
        User user = findByUsername(trim(username));
        if (user == null || !PasswordUtil.verify(password == null ? "" : password, user.salt, user.passwordHash)) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return user;
    }

    public String issueToken(User user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokens.put(token, new Token(user.id, user.role, LocalDateTime.now().plusHours(TOKEN_HOURS)));
        return token;
    }

    public void logout(String token) {
        if (token != null) {
            tokens.remove(token);
        }
    }

    /** 从请求头取 token：支持 "Authorization: Bearer xxx" 或 "X-Token: xxx" */
    public String tokenOf(String authorization, String xToken) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7).trim();
        }
        if (xToken != null && !xToken.isBlank()) {
            return xToken.trim();
        }
        return null;
    }

    /** 返回当前用户，未登录返回 null */
    public User currentUser(String authorization, String xToken) {
        String token = tokenOf(authorization, xToken);
        if (token == null) return null;

        Token t = tokens.get(token);
        if (t == null) return null;
        if (t.expiresAt.isBefore(LocalDateTime.now())) {
            tokens.remove(token);
            return null;
        }
        return findById(t.userId);
    }

    public User requireUser(String authorization, String xToken) {
        User u = currentUser(authorization, xToken);
        if (u == null) {
            throw new AuthException("请先登录");
        }
        return u;
    }

    public User requireAdmin(String authorization, String xToken) {
        User u = requireUser(authorization, xToken);
        if (!"ADMIN".equals(u.role)) {
            throw new AuthException("需要管理员权限");
        }
        return u;
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
