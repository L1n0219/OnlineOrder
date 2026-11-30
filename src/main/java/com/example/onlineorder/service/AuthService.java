package com.example.onlineorder.service;

import com.example.onlineorder.pojo.DTO.auth.WxLoginDTO;
import com.example.onlineorder.pojo.VO.auth.CustomerLoginVO;

/**
 * 认证 Service 接口（顾客端登录 / 统一退出）。
 * <p>
 * 员工登录在 {@link EmployeeService#login} 里，这里只负责顾客微信登录与退出登录。
 */
public interface AuthService {

    /**
     * 顾客微信登录（2 号接口）。
     *
     * @param dto 微信登录凭证
     * @return 顾客 token 与基本信息
     */
    CustomerLoginVO customerLogin(WxLoginDTO dto);

    /**
     * 退出登录（3 号接口）：员工/管理员与顾客两套账号体系一起注销。
     */
    void logout();
}