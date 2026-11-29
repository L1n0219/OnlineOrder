package com.example.onlineorder.config;

import cn.dev33.satoken.stp.StpLogic;

/**
 * 顾客端的 Sa-Token 登录逻辑（多账号体系）。
 * <p>
 * 员工/管理员共用默认的 {@code StpUtil}（loginType = "login"），
 * 顾客用这里独立的 loginType = "customer"，两套 token 互不干扰：
 * 顾客 token 调员工接口会判定未登录，员工 token 也进不了顾客接口。
 */
public final class StpCustomerUtil {

    /** 顾客账号体系的 loginType */
    public static final String TYPE = "customer";

    /** 顾客专属的 Sa-Token 逻辑对象 */
    public static final StpLogic STP_LOGIC = new StpLogic(TYPE);

    private StpCustomerUtil() {
    }

    /** 顾客登录，把顾客编号当作 loginId */
    public static void login(Object id) {
        STP_LOGIC.login(id);
    }

    /** 顾客退出登录 */
    public static void logout() {
        STP_LOGIC.logout();
    }

    /** 校验顾客是否登录，未登录抛 NotLoginException（由全局异常处理器转成 401） */
    public static void checkLogin() {
        STP_LOGIC.checkLogin();
    }

    /** 当前登录顾客编号 */
    public static long getLoginIdAsLong() {
        return Long.parseLong(String.valueOf(STP_LOGIC.getLoginId()));
    }

    /** 当前 token 值 */
    public static String getTokenValue() {
        return STP_LOGIC.getTokenValue();
    }
}