package com.example.onlineorder.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.onlineorder.common.PageResult;
import com.example.onlineorder.common.constant.GenderEnum;
import com.example.onlineorder.common.constant.RoleEnum;
import com.example.onlineorder.common.exception.BusinessException;
import com.example.onlineorder.mapper.EmployeeMapper;
import com.example.onlineorder.mapper.OrderMapper;
import com.example.onlineorder.mapper.PickupWindowMapper;
import com.example.onlineorder.pojo.DTO.admin.RegisterDTO;
import com.example.onlineorder.pojo.DTO.admin.UpdateEmployeeDTO;
import com.example.onlineorder.pojo.DTO.auth.LoginDTO;
import com.example.onlineorder.pojo.VO.admin.EmployeeVO;
import com.example.onlineorder.pojo.VO.auth.LoginVO;
import com.example.onlineorder.pojo.VO.order.PaymentRecordVO;
import com.example.onlineorder.pojo.entity.Employee;
import com.example.onlineorder.pojo.entity.Order;
import com.example.onlineorder.pojo.entity.PickupWindow;
import com.example.onlineorder.service.EmployeeService;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 员工 Service 实现。
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Resource
    private EmployeeMapper employeeMapper;

    @Resource
    private PickupWindowMapper pickupWindowMapper;

    @Resource
    private OrderMapper orderMapper;

    /** BCrypt 加密器：既用于登录比对，也用于新增员工时把明文密码加密成哈希 */
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 员工登录。
     * <p>
     * 流程：按用户名查员工 → BCrypt 比对密码 → Sa-Token 登录生成 token → 返回 token 和员工信息。
     * 注意：用户不存在和密码错误统一返回「用户名或密码错误」，不区分提示，
     * 避免让攻击者通过报错判断某个账号是否存在。
     */
    @Override
    public LoginVO login(LoginDTO dto) {
        // 1. 按用户名查员工（username 有唯一索引，最多返回一条）
        Employee emp = employeeMapper.selectOne(
                new LambdaQueryWrapper<Employee>().eq(Employee::getUsername, dto.getUsername()));

        // 2. 用户不存在 或 密码不匹配，统一抛业务异常
        if (emp == null || !encoder.matches(dto.getPassword(), emp.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 3. 登录：把员工编号作为 Sa-Token 的登录凭证（loginId）
        StpUtil.login(emp.getEmployeeId());

        // 4. 组装返回结果，token 由前端后续放进 satoken 请求头
        return new LoginVO(
                StpUtil.getTokenValue(),
                emp.getEmployeeId(),
                emp.getUsername(),
                emp.getName(),
                emp.getRole());
    }

    /**
     * 新增员工（初始化管理员时 role 传 2）。
     * <p>
     * 流程：检查用户名是否重复 → 用 BCrypt 加密明文密码 → 组装实体入库。
     * 密码只存 BCrypt 哈希，绝不存明文。
     */
    @Override
    public void register(RegisterDTO dto) {
        // 1. 检查用户名是否已存在（提前给出友好提示，而不是等唯一索引抛异常）
        Long count = employeeMapper.selectCount(
                new LambdaQueryWrapper<Employee>().eq(Employee::getUsername, dto.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 2. 组装实体，密码用 BCrypt 加密后存哈希
        Employee emp = new Employee();
        emp.setUsername(dto.getUsername());
        emp.setPasswordHash(encoder.encode(dto.getPassword()));
        emp.setName(dto.getName());
        emp.setRole(dto.getRole() == null ? RoleEnum.EMPLOYEE : dto.getRole());
        emp.setGender(dto.getGender() == null ? GenderEnum.UNKNOWN : dto.getGender());
        emp.setBirthDate(dto.getBirthDate());
        emp.setIdCardNum(dto.getIdCardNum());

        // 3. 入库
        employeeMapper.insert(emp);
    }

    /**
     * 修改员工信息（20 号接口）。
     * <p>
     * 采用「部分更新」：请求体里为 null 的字段保持原值，只改传了值的字段。
     * 校验点：
     * 1) 员工必须存在；
     * 2) 角色只能是 1（员工）或 2（管理员），且系统只允许一个管理员账号；
     * 3) 性别只能是 0/1/2；
     * 4) 出生日期不能晚于今天；
     * 5) 证件号不能与其他人重复（表上有唯一索引，这里提前给出友好提示）。
     */
    @Override
    public void updateEmployee(Long employeeId, UpdateEmployeeDTO dto) {
        if (employeeId == null) {
            throw new BusinessException("员工编号不能为空");
        }
        if (dto == null) {
            throw new BusinessException("请求参数不能为空");
        }

        // 1. 先确认员工存在，避免 updateById 静默影响 0 行
        Employee emp = employeeMapper.selectById(employeeId);
        if (emp == null) {
            throw new BusinessException("未找到编号为 " + employeeId + " 的员工");
        }

        // 2. 姓名
        if (dto.getName() != null) {
            String name = dto.getName().trim();
            if (name.isEmpty()) {
                throw new BusinessException("姓名不能为空");
            }
            if (name.length() > 50) {
                throw new BusinessException("姓名长度不能超过 50 个字符");
            }
            emp.setName(name);
        }

        // 3. 角色：只允许 1/2，且不能出现第二个管理员
        if (dto.getRole() != null) {
            RoleEnum role = dto.getRole();
            if (role != RoleEnum.EMPLOYEE && role != RoleEnum.ADMIN) {
                throw new BusinessException("角色只能是 1（员工）或 2（管理员）");
            }
            if (role == RoleEnum.ADMIN && !Objects.equals(emp.getRole(), RoleEnum.ADMIN)) {
                Long adminCount = employeeMapper.selectCount(
                        new LambdaQueryWrapper<Employee>().eq(Employee::getRole, 2));
                if (adminCount != null && adminCount > 0) {
                    throw new BusinessException("系统已存在管理员账号，不能把该员工提升为管理员");
                }
            }
            // 降级保护：系统必须始终保留一个管理员，禁止把（最后一个）管理员降为员工
            if (role == RoleEnum.EMPLOYEE && Objects.equals(emp.getRole(), RoleEnum.ADMIN)) {
                throw new BusinessException("系统必须保留至少一个管理员账号，不能把管理员降级为员工");
            }
            emp.setRole(role);
        }

        // 4. 性别
        if (dto.getGender() != null) {
            GenderEnum gender = dto.getGender();
            if (!GenderEnum.UNKNOWN.equals(gender) && !GenderEnum.MALE.equals(gender) && !GenderEnum.FEMALE.equals(gender)) {
                throw new BusinessException("性别只能是 0（未知）、1（男）、2（女）");
            }
            emp.setGender(gender);
        }

        // 5. 出生日期
        if (dto.getBirthDate() != null) {
            if (dto.getBirthDate().isAfter(LocalDate.now())) {
                throw new BusinessException("出生日期不能晚于今天");
            }
            emp.setBirthDate(dto.getBirthDate());
        }

        // 6. 证件号：唯一校验（只在真的改了的时候查一次）
        if (dto.getIdCardNum() != null) {
            String idCard = dto.getIdCardNum().trim();
            if (idCard.isEmpty()) {
                throw new BusinessException("证件号不能为空");
            }
            if (idCard.length() > 18) {
                throw new BusinessException("证件号长度不能超过 18 个字符");
            }
            if (!idCard.equals(emp.getIdCardNum())) {
                Long dup = employeeMapper.selectCount(
                        new LambdaQueryWrapper<Employee>().eq(Employee::getIdCardNum, idCard));
                if (dup != null && dup > 0) {
                    throw new BusinessException("该证件号已被其他员工使用");
                }
                emp.setIdCardNum(idCard);
            }
        }

        // 7. 更新：实体是从数据库查出来的，updateById 只会写回这张表
        employeeMapper.updateById(emp);
    }

    /**
     * 重置员工密码（21 号接口）。
     * <p>
     * 管理员给指定员工设置新密码：员工必须存在，新密码用 BCrypt 加密后写回 password_hash。
     * 明文密码不落库、不打日志。
     */
    @Override
    public void resetPassword(Long employeeId, String newPassword) {
        if (employeeId == null) {
            throw new BusinessException("员工编号不能为空");
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new BusinessException("新密码不能为空");
        }

        Employee emp = employeeMapper.selectById(employeeId);
        if (emp == null) {
            throw new BusinessException("未找到编号为 " + employeeId + " 的员工");
        }

        emp.setPasswordHash(encoder.encode(newPassword));
        employeeMapper.updateById(emp);
    }

    /**
     * 查询员工列表（19 号接口）。
     * <p>
     * 分页返回全部员工（含管理员），按员工编号升序。
     * 返回 Employee 实体，其中 passwordHash 已用 @JsonIgnore 屏蔽。
     */
    @Override
    public Page<EmployeeVO> listEmployees(long page, long size) {
        // 分页参数兜底：页码最小 1，每页条数限制在 [1, 100] 之间
        page = Math.max(page, 1);
        size = size < 1 ? 10 : size;
        size = Math.min(size, 100);

        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Employee::getEmployeeId);   // 按员工编号升序

        Page<Employee> empPage = employeeMapper.selectPage(new Page<>(page, size), wrapper);
        // convert 把 Page<Employee> 转成 Page<EmployeeVO>（返回值声明为 IPage，实际对象就是 Page）
        return (Page<EmployeeVO>) empPage.convert(this::toVO);
    }

    /**
     * 员工实体 → 员工 VO 的字段映射。
     * <p>
     * 列表接口只暴露安全字段（编号/账号/姓名/角色/性别），不含密码哈希、出生日期、证件号。
     */
    private EmployeeVO toVO(Employee emp) {
        EmployeeVO vo = new EmployeeVO();
        vo.setEmployeeId(emp.getEmployeeId());
        vo.setUserName(emp.getUsername());   // 注意：Employee.username → VO.userName（字段名不同）
        vo.setName(emp.getName());
        vo.setRole(emp.getRole());
        vo.setGender(emp.getGender());
        return vo;
    }

    /**
     * 删除员工（23 号接口）。
     * <p>
     * 校验点：
     * 1) 员工必须存在；
     * 2) 该员工不能还负责取餐窗口。pickup_window.employee_id 有外键
     *    （fk_window_employee）且列 NOT NULL，直接删会撞外键约束，
     *    所以这里提前查出窗口数量并给出可读提示。
     */
    @Override
    public void deleteEmployee(Long employeeId) {
        if (employeeId == null) {
            throw new BusinessException("员工编号不能为空");
        }

        Employee emp = employeeMapper.selectById(employeeId);
        if (emp == null) {
            throw new BusinessException("员工不存在：" + employeeId);
        }

        if (emp.getRole() == RoleEnum.ADMIN) {
            throw new BusinessException("不能删除管理员账号");
        }

        Long windowCount = pickupWindowMapper.selectCount(
                new LambdaQueryWrapper<PickupWindow>().eq(PickupWindow::getEmployeeId, employeeId));
        if (windowCount != null && windowCount > 0) {
            throw new BusinessException("该员工仍负责 " + windowCount + " 个取餐窗口，请先在窗口管理中调整负责人");
        }

        employeeMapper.deleteById(employeeId);
    }

    /**
     * 查询某员工负责的所有取餐窗口。
     * <p>
     * pickup_window 表的 employee_id 未加唯一索引，一名员工可能负责多个窗口，
     * 所以这里用 selectList 按 employee_id 查出全部窗口。
     */
    @Override
    public List<PickupWindow> getPickupWindow(Long empId) {
        return pickupWindowMapper.selectList(new LambdaQueryWrapper<PickupWindow>()
                .eq(PickupWindow::getEmployeeId, empId));
    }

    /**
     * 查询某员工负责窗口的消费记录（已支付订单）。
     * <p>
     * 流程：拿员工负责的窗口编号列表 → 查这些窗口的已支付订单（按支付时间倒序）
     * → 把订单实体映射成 PaymentRecordVO（只暴露支付相关字段）。
     */
    @Override
    public List<PaymentRecordVO> getPaymentRecord(Long empId) {
        // 1. 拿员工负责的窗口编号列表
        List<Long> windowIds = getPickupWindow(empId).stream()
                .map(PickupWindow::getWindowId)
                .toList();
        if (windowIds.isEmpty()) {
            return new ArrayList<>();   // 没负责任何窗口，直接返回空列表
        }

        // 2. 查这些窗口的已支付订单（paid_at 非空），按支付时间倒序
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Order::getWindowId, windowIds)
                .isNotNull(Order::getPaidTime)
                .orderByDesc(Order::getPaidTime);
        List<Order> orders = orderMapper.selectList(wrapper);

        // 3. 把 Order 列表映射成 PaymentRecordVO 列表（Stream 写法，等价于 for 循环）
        return orders.stream()
                .map(o -> {
                    // 对每个订单 o，新建一个 VO，把支付相关的字段逐个搬过去
                    PaymentRecordVO paymentRecordVO = new PaymentRecordVO();
                    paymentRecordVO.setOrderId(o.getOrderId());              // 订单编号
                    paymentRecordVO.setPaidAt(o.getPaidTime());              // 支付时间（Order.paidTime → VO.paidAt）
                    paymentRecordVO.setPayableAmount(o.getPayableAmount());  // 实付金额
                    paymentRecordVO.setPayMethod(o.getPayMethod());          // 支付方式（枚举）
                    return paymentRecordVO;
                })
                .toList();   // 把 Stream 收集回 List<PaymentRecordVO>
    }
}