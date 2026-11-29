package com.example.onlineorder.pojo.DTO.order;

import com.example.onlineorder.common.constant.PayMethodEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 支付订单请求体（DTO），对应接口 7：POST /api/orders/{id}/pay。
 * <p>
 * 顾客编号从顾客登录后的 token 里取，不再由请求体传入。
 */
@Data
public class PayOrderDTO {

    /** 支付方式：1 微信，2 支付宝，3 其他 */
    @Schema(example = "1")
    @NotNull(message = "支付方式不能为空")
    private PayMethodEnum payMethod;
}