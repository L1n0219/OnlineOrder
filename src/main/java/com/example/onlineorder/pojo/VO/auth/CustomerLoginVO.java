package com.example.onlineorder.pojo.VO.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 顾客登录成功后的返回结果（VO）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerLoginVO {

    /** 登录令牌，前端后续放在 satoken 请求头里 */
    private String token;

    /** 顾客编号 */
    private Long customerId;

    /** 昵称 */
    private String nickname;

    /** 手机号 */
    private String phoneNum;
}