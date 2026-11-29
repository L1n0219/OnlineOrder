package com.example.onlineorder.pojo.VO.order;

import com.example.onlineorder.common.constant.PayMethodEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentRecordVO {
    private Long orderId;
    private LocalDateTime paidAt;
    private PayMethodEnum payMethod;
    private BigDecimal payableAmount;
}
