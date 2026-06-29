package com.common.exception;

public class BizException extends RuntimeException {

    private final BizCodeEnume bizCodeEnume;

    public BizException(BizCodeEnume bizCodeEnume) {
        super(bizCodeEnume.getMsg());
        this.bizCodeEnume = bizCodeEnume;
    }

    public int getCode() {
        return bizCodeEnume.getCode();
    }

    public String getMsg() {
        return bizCodeEnume.getMsg();
    }
}
