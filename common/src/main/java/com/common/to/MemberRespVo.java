package com.common.to;

import lombok.Data;

@Data
public class MemberRespVo {

    private Long id;
    private String username;
    private String nickname;
    private Integer integration;
}
