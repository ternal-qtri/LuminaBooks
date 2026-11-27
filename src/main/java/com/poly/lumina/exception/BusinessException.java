package com.poly.lumina.exception;

/** Lỗi nghiệp vụ, message được hiển thị trực tiếp cho người dùng. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
