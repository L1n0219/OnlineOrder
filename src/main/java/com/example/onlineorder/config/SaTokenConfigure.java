package com.example.onlineorder.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 拦截器配置。
 * <p>
 * 规则：
 * 1) 放行登录接口、公开菜品、Swagger；
 * 2) 其余接口要求「已登录」（员工/管理员 token）；
 * 3) /api/admin/** 要求 admin 角色；
 * 4) /api/customer/** 与 /api/orders/**（顾客下单/支付/取消）要求是「顾客」账号体系登录的。
 */
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 1. 放行：登录接口 + 公开的菜品浏览 + 顾客/下单接口 + Swagger 文档
            SaRouter.match("/**")
                    .notMatch("/api/auth/**", "/api/dishes/**",
                              "/api/customer/**", "/api/orders/**",
                              "/api/windows/**", "/api/uploads/**",
                              "/swagger-ui/**", "/swagger-ui.html",
                              "/v3/api-docs/**", "/v3/api-docs")
                    .check(r -> StpUtil.checkLogin());

            // 2. 管理员专属：/api/admin/** 必须是 admin 角色
            SaRouter.match("/api/admin/**")
                    .check(r -> StpUtil.checkRole("admin"));

            // 3. 顾客专属：顾客端接口与下单/支付/取消，必须用顾客账号体系登录
            SaRouter.match("/api/customer/**", "/api/orders/**")
                    .check(r -> StpCustomerUtil.checkLogin());
        })).addPathPatterns("/**");
    }
}