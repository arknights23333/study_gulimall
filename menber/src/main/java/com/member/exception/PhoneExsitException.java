package com.member.exception;

public class PhoneExsitException extends RuntimeException {

    public PhoneExsitException() {
        super("手机号已存在");
    }

    public PhoneExsitException(String message) {
        super(message);
    }
}
