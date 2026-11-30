package com.example.onlineorder.config;

import cn.dev33.satoken.stp.StpInterface;
import com.example.onlineorder.common.constant.RoleEnum;
import com.example.onlineorder.mapper.EmployeeMapper;
import com.example.onlineorder.pojo.entity.Employee;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Sa-Token 权限数据源实现。
 * <p>
 * Sa-Token 在做角色/权限校验（{@code checkRole}）时不会自己查库，而是回调这个接口，
 * 问「当前登录主体有哪些角色」。所以这里要按 loginType 区分两套账号体系：
 * - loginType = "login"    → 员工/管理员（默认 StpUtil）
 * - loginType = "customer" → 顾客（StpCustomerUtil）
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Resource
    private EmployeeMapper employeeMapper;

    /**
     * 权限码列表：本项目只用角色控制，没有细分权限码，返回空列表即可。
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return new ArrayList<>();
    }

    /**
     * 角色列表。
     * <p>
     * 顾客账号体系直接返回 "customer"；员工体系则按 employee 表的 role 翻译成 admin / staff。
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<String> roles = new ArrayList<>();

        // 顾客账号体系：loginId 是顾客编号，不查员工表
        if (StpCustomerUtil.TYPE.equals(loginType)) {
            roles.add("customer");
            return roles;
        }

        // loginId 可能是 Long 也可能是 String（取决于 Sa-Token 内部存储），统一转成 Long
        Long employeeId = Long.valueOf(String.valueOf(loginId));
        Employee emp = employeeMapper.selectById(employeeId);

        // 查不到用户就返回空列表，checkRole 自然会判定为无权限
        if (emp == null) {
            return roles;
        }

        if (emp.getRole() == RoleEnum.ADMIN) {
            roles.add("admin");   // 管理员
        } else {
            roles.add("staff");   // 普通员工
        }
        return roles;
    }
}