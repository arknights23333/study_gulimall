package com.member.exception;

import com.common.exception.BizCodeEnume;
import com.common.exception.BizException;
import com.common.utils.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice(basePackages = "com.member")
public class MemberExceptionHandler {

    @ExceptionHandler(BizException.class)
    public R handleBizException(BizException e) {
        log.error("业务异常：code={}, msg={}", e.getCode(), e.getMsg());
        return R.error(e.getCode(), e.getMsg());
    }

    @ExceptionHandler(PhoneExsitException.class)
    public R handlePhoneExsitException(PhoneExsitException e) {
        log.error("手机号已存在异常：{}", e.getMessage());
        return R.error(BizCodeEnume.PHONE_EXIST_EXCEPTION.getCode(),
                BizCodeEnume.PHONE_EXIST_EXCEPTION.getMsg());
    }

    @ExceptionHandler(UsernameExistException.class)
    public R handleUsernameExistException(UsernameExistException e) {
        log.error("用户名已存在异常：{}", e.getMessage());
        return R.error(BizCodeEnume.USER_EXIST_EXCEPTION.getCode(),
                BizCodeEnume.USER_EXIST_EXCEPTION.getMsg());
    }

    @ExceptionHandler(Throwable.class)
    public R handleException(Throwable t) {
        log.error("未知异常：", t);
        return R.error(BizCodeEnume.UNKNOW_EXCEPTION.getCode(), BizCodeEnume.UNKNOW_EXCEPTION.getMsg());
    }
}
