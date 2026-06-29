package com.auth.vo;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

/**
 * 用户登录 VO
 */
@Data
public class UserLoginVo {

    @NotBlank(message = "登录账号不能为空")
    private String loginacct;

    @NotBlank(message = "密码不能为空")
    @Length(min = 6, max = 20, message = "密码长度需在6-20位之间")
    private String password;
}
