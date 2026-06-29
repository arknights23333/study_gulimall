package com.member.exception;

public class UsernameExistException extends RuntimeException {

    public UsernameExistException() {
        super("用户名已存在");
    }

    public UsernameExistException(String message) {
        super(message);
    }
}
