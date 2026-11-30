package com.example.onlineorder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.onlineorder.pojo.DTO.admin.RegisterDTO;
import com.example.onlineorder.pojo.DTO.admin.UpdateEmployeeDTO;
import com.example.onlineorder.pojo.DTO.auth.LoginDTO;
import com.example.onlineorder.pojo.VO.admin.EmployeeVO;
import com.example.onlineorder.pojo.VO.auth.LoginVO;
import com.example.onlineorder.pojo.VO.order.PaymentRecordVO;
import com.example.onlineorder.pojo.entity.Employee;
import com.example.onlineorder.pojo.entity.PickupWindow;

import java.util.List;

/**
 * 员工 Service 接口。
 */
public interface EmployeeService {

    /**
     * 员工登录：校验用户名密码，成功后生成 token。
     *
     * @param dto 登录请求体（用户名 + 密码）
     * @return 登录结果（token + 员工信息）
     */
    LoginVO login(LoginDTO dto);

    /**
     * 新增员工（也可用于初始化管理员：role 传 2）。
     *
     * @param dto 新增员工的请求体
     */
    void register(RegisterDTO dto);

    /**
     * 修改员工信息（只更新请求体里传了值的字段）。
     *
     * @param employeeId 员工编号
     * @param dto        要修改的内容
     */
    void updateEmployee(Long employeeId, UpdateEmployeeDTO dto);

    /**
     * 重置员工密码（管理员操作）。
     *
     * @param employeeId  员工编号
     * @param newPassword 新密码明文，后端 BCrypt 加密后入库
     */
    void resetPassword(Long employeeId, String newPassword);

    /**
     * 查询某员工负责的所有取餐窗口。
     *
     * @param empId 员工编号
     * @return 该员工负责的窗口列表（一名员工可能负责多个窗口，故返回 List）
     */
    List<PickupWindow> getPickupWindow(Long empId);

    /**
     * 查询某员工负责窗口的消费记录（已支付订单）。
     *
     * @param empId 员工编号
     * @return 消费记录列表（一个员工可能有多个窗口、多条支付记录）
     */
    List<PaymentRecordVO> getPaymentRecord(Long empId);

    /**
     * 查询员工列表（19 号接口）。
     * <p>
     * 分页返回全部员工（含管理员），按员工编号升序；
     * 返回实体的 passwordHash 已用 @JsonIgnore 屏蔽，不会出现在响应里。
     *
     * @param page 页码（从 1 开始）
     * @param size 每页条数
     * @return 员工分页结果
     */
    Page<EmployeeVO> listEmployees(long page, long size);

    /**
     * 删除员工（23 号接口）。
     * <p>
     * 员工必须存在，且不能还负责取餐窗口（pickup_window 上有外键约束）。
     *
     * @param employeeId 员工编号
     */
    void deleteEmployee(Long employeeId);
}