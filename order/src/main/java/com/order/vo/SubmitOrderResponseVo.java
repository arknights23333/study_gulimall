package com.order.vo;

import com.order.entity.OrderEntity;
import lombok.Data;

@Data
public class SubmitOrderResponseVo{
private OrderEntity order;
private Integer code;//状态码，0成功
}
