package com.max.hotel;

/** 未登录 / 无权限，统一映射成 401 / 403 */
public class AuthException extends RuntimeException {

    private final int status;

    public AuthException(String message) {
        this(message, 401);
    }

    public AuthException(String message, int status) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
