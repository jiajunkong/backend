package com.max.hotel;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 预订接口
 *
 * GET  /api/bookings              查询全部订单（可按手机号过滤）
 * GET  /api/bookings/mine         当前登录用户的订单（需 token）
 * POST /api/bookings              提交预订（登录用户自动绑定 user_id）
 * POST /api/bookings/{no}/cancel  取消订单
 * GET  /api/bookings/items        项目价目表
 */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService service;
    private final AuthService auth;

    public BookingController(BookingService service, AuthService auth) {
        this.service = service;
        this.auth = auth;
    }

    @GetMapping
    public List<Booking> list(
            @RequestParam(required = false) String phone,
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        User user = auth.requireUser(a, x);   // 未登录不允许查订单
        if ("ADMIN".equals(user.role)) {
            return service.list(phone);       // 管理员可按手机号查全部
        }
        return service.listMine(user.id);     // 普通用户只能看自己的
    }

    @GetMapping("/mine")
    public List<Booking> mine(
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        User user = auth.requireUser(a, x);
        return service.listMine(user.id);
    }

    @PostMapping
    public ResponseEntity<Booking> create(
            @RequestBody BookingRequest req,
            @RequestHeader(value = "Authorization", required = false) String a,
            @RequestHeader(value = "X-Token", required = false) String x) {
        User user = auth.requireUser(a, x);   // 必须登录才能下单
        Booking saved = service.create(req, user.id);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/{orderNo}/cancel")
    public ResponseEntity<Map<String, Object>> cancel(@PathVariable String orderNo) {
        boolean ok = service.cancel(orderNo);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", ok);
        body.put("message", ok ? "订单已取消" : "订单不存在或已完成");
        return ok ? ResponseEntity.ok(body) : ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @GetMapping("/items")
    public List<Map<String, Object>> items() {
        return service.itemList();
    }
}
