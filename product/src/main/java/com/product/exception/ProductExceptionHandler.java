package com.product.exception;


import com.common.exception.BizCodeEnume;
import com.common.utils.R;
import lombok.extern.slf4j.Slf4j;

import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice(basePackages="com.product")
public class ProductExceptionHandler {
    @ExceptionHandler(value= MethodArgumentNotValidException.class)
    public R MethodArgumentNotValidExceptionHandler(MethodArgumentNotValidException e)
    {
        log.error("数据校验出现问题{}，异常类型{}", e.getMessage(),e.getClass());

        BindingResult bingdingRequest=e.getBindingResult();
        Map<String,String> M= new HashMap<>();
        bingdingRequest.getFieldErrors().forEach(fieldError -> {
            M.put(fieldError.getField(),fieldError.getDefaultMessage());
        });

        return  R.error(BizCodeEnume.VAILD_EXCEPTION.getCode(),BizCodeEnume.VAILD_EXCEPTION.getMsg()).put("data",M);
    }

    @ExceptionHandler(Throwable.class)
    public R handleException(Throwable t) {
        log.error("未知异常：", t);
        return R.error(BizCodeEnume.UNKNOW_EXCEPTION.getCode(), BizCodeEnume.UNKNOW_EXCEPTION.getMsg());
    }

}
