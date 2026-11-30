package com.max.hotel;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 用户实体（passwordHash / salt 不返回给前端）
 */
public class User {

    public Long id;
    public String username;
    @JsonIgnore public String passwordHash;
    @JsonIgnore public String salt;
    public String nickname;
    public String phone;
    public String role;
    public Integer points;
    public LocalDateTime createdAt;
}
