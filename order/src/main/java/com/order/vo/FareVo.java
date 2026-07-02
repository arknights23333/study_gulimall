package com.order.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 运费 VO
 */
@Data
public class FareVo {

    private MemberAddressVo address;
    private BigDecimal fare;

}
