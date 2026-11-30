package com.example.onlineorder.pojo.DTO.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 顾客微信登录请求体（DTO），对应接口 2：POST /api/auth/customer/wx-login。
 * <p>
 * 真实项目里 code 是 wx.login() 返回的临时凭证，服务端要用 appid + secret 调微信
 * jscode2session 接口换成 openid；课程演示环境没有微信 appid，
 * 因此约定把 code 直接当作 openid 使用（样例数据里的 openid 见 sample_data.sql）。
 */
@Data
public class WxLoginDTO {

    /** 微信登录凭证（演示环境：直接填顾客的 wechat_openid） */
    @Schema(example = "oX6tN0p1q2r3s4t5u6v7w8x9y0z1a2b")
    @NotBlank(message = "微信登录凭证 code 不能为空")
    private String code;
}