package com.max.hotel;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 注册 / 登录 / 登出 / 当前用户 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    public static class LoginRequest {
        public String username;
        public String password;
        public String nickname;
        public String phone;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody LoginRequest req) {
        User user = auth.register(req.username, req.password, req.nickname, req.phone);
        return ResponseEntity.ok(payload(user, auth.issueToken(user), "注册成功"));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest req) {
        User user = auth.login(req.username, req.password);
        return ResponseEntity.ok(payload(user, auth.issueToken(user), "登录成功"));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-Token", required = false) String xToken) {
        auth.logout(auth.tokenOf(authorization, xToken));
        return ResponseEntity.ok(simple(true, "已退出登录"));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-Token", required = false) String xToken) {
        User user = auth.requireUser(authorization, xToken);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("user", user);
        return ResponseEntity.ok(body);
    }

    private static Map<String, Object> payload(User user, String token, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("message", message);
        body.put("token", token);
        body.put("user", user);
        return body;
    }

    public static Map<String, Object> simple(boolean ok, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", ok);
        body.put("message", message);
        return body;
    }
}
