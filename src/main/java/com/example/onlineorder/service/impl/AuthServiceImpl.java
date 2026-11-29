package com.example.onlineorder.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.onlineorder.common.exception.BusinessException;
import com.example.onlineorder.config.StpCustomerUtil;
import com.example.onlineorder.mapper.CustomerMapper;
import com.example.onlineorder.pojo.DTO.auth.WxLoginDTO;
import com.example.onlineorder.pojo.VO.auth.CustomerLoginVO;
import com.example.onlineorder.pojo.entity.Customer;
import com.example.onlineorder.service.AuthService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 认证 Service 实现。
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Resource
    private CustomerMapper customerMapper;

    /**
     * 顾客微信登录。
     * <p>
     * 演示环境没有微信 appid，约定把 code 直接当作 openid 使用（真实项目应调 jscode2session 换取）。
     * 查到顾客后用顾客账号体系登录，token 与员工 token 互不干扰。
     */
    @Override
    public CustomerLoginVO customerLogin(WxLoginDTO dto) {
        String openid = dto.getCode().trim();
        Customer customer = customerMapper.selectOne(
                new LambdaQueryWrapper<Customer>().eq(Customer::getWechatOpenId, openid));
        if (customer == null) {
            throw new BusinessException("该微信用户尚未注册，请先完成微信授权注册");
        }

        StpCustomerUtil.login(customer.getCustomerId());
        return new CustomerLoginVO(
                StpCustomerUtil.getTokenValue(),
                customer.getCustomerId(),
                customer.getName(),
                customer.getPhoneNum());
    }

    /**
     * 退出登录：两套账号体系都注销一次，谁登录了都能退干净。
     */
    @Override
    public void logout() {
        StpUtil.logout();          // 员工 / 管理员
        StpCustomerUtil.logout();  // 顾客
    }
}