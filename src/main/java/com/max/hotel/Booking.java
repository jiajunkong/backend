package com.max.hotel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预订订单实体（字段名与前端 booking.js 使用的字段保持一致）
 */
public class Booking {

    public Long id;
    public String no;            // 对应表字段 order_no
    public Long userId;          // 下单用户，游客为空
    public String item;
    public String unit;
    public BigDecimal price;
    public Integer qty;
    public Integer nights;
    public LocalDate checkin;
    public LocalDate checkout;
    public BigDecimal total;
    public String name;
    public String phone;
    public String note;
    public String status;
    public LocalDateTime createdAt;
}
