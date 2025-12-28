package com.qfedu.order.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
@Data
public class OrderSubmitDTO {
    @NotBlank(message="收货人必填")
    private String receiverName;

    @Pattern(regexp="^1\\d{10}$", message="手机号格式不正确")
    private String receiverMobile;

    @NotBlank(message="收货地址必填")
    private String receiverAddress;

    private String untitled;
}