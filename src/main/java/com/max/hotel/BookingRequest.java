package com.max.hotel;

import java.time.LocalDate;

/**
 * 前端提交预订时的请求体
 */
public class BookingRequest {
    public String item;
    public Integer qty;
    public LocalDate checkin;
    public LocalDate checkout;
    public String name;
    public String phone;
    public String note;
}
