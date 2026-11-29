package com.example.onlineorder.controller;

import com.example.onlineorder.common.Result;
import com.example.onlineorder.pojo.DTO.auth.LoginDTO;
import com.example.onlineorder.pojo.DTO.auth.WxLoginDTO;
import com.example.onlineorder.pojo.VO.auth.CustomerLoginVO;
import com.example.onlineorder.pojo.VO.auth.LoginVO;
import com.example.onlineorder.service.AuthService;
import com.example.onlineorder.service.EmployeeService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证相关接口，统一前缀 /api/auth。
 * <p>
 * 注意：/api/auth/** 已在 SaTokenConfigure 里放行，登录接口不需要带 token。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private EmployeeService employeeService;

    @Resource
    private AuthService authService;

    /**
     * 员工登录（接口清单编号见认证组）。
     * <p>
     * 请求体：{ "username": "...", "password": "..." }。
     */
    @PostMapping("/employee/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok("登录成功", employeeService.login(dto));
    }

    /**
     * 顾客微信登录（2 号接口）。
     * <p>
     * 请求体：{ "code": "..." }；演示环境 code 直接填顾客的 wechat_openid。
     */
    @PostMapping("/customer/wx-login")
    public Result<CustomerLoginVO> wxLogin(@Valid @RequestBody WxLoginDTO dto) {
        return Result.ok("登录成功", authService.customerLogin(dto));
    }

    /**
     * 退出登录（3 号接口）：员工、管理员、顾客都适用。
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.ok("已退出登录", null);
    }
}