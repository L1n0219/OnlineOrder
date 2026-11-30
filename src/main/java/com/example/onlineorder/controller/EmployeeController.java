package com.example.onlineorder.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.onlineorder.common.PageResult;
import com.example.onlineorder.common.Result;
import com.example.onlineorder.common.constant.OrderStatusEnum;
import com.example.onlineorder.pojo.VO.order.OrderDetailVO;
import com.example.onlineorder.pojo.VO.order.PaymentRecordVO;
import com.example.onlineorder.pojo.entity.Order;
import com.example.onlineorder.pojo.entity.PickupWindow;
import com.example.onlineorder.service.EmployeeService;
import com.example.onlineorder.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 员工端接口，统一前缀 /api/employee。
 * <p>
 * 面向「已登录员工」，这些接口会被 Sa-Token 拦截器要求登录（不带 token 会返回 401）。
 */
@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    @Resource
    private EmployeeService employeeService;

    @Resource
    private OrderService orderService;

    /**
     * 获取当前登录员工负责的取餐窗口。
     * <p>
     * 员工编号不从请求参数取，而是用 StpUtil.getLoginIdAsLong() 从 token 里解析，
     * 防止员工伪造别人的 id 去查别人的窗口（越权）。
     */
    @GetMapping("/windows")
    public Result<List<PickupWindow>> getMyWindow() {
        Long empId = StpUtil.getLoginIdAsLong();
        List<PickupWindow> windows = employeeService.getPickupWindow(empId);
        return Result.ok("已找到负责窗口", windows);
    }

    /**
     * 分页查询当前员工负责窗口的订单，可按状态筛选。
     * <p>
     * 员工编号从 token 解析，再查其负责的窗口，按窗口编号列表查订单；
     * status 可选，不传则查全部状态。
     */
    @GetMapping("/orders")
    public Result<PageResult<Order>> listOrdersWithStatus(@RequestParam(defaultValue = "1") long page,
                                                          @RequestParam(defaultValue = "10") long size,
                                                          @RequestParam(required = false) OrderStatusEnum status) {
        Long empId = StpUtil.getLoginIdAsLong();
        // 查员工负责的窗口，提取窗口编号列表
        List<PickupWindow> windows = employeeService.getPickupWindow(empId);
        List<Long> windowIds = windows.stream()
                .map(PickupWindow::getWindowId).toList();
        Page<Order> result = orderService.listOrdersWithStatus(page, size, status, windowIds);
        return Result.ok("成功获取订单列表", new PageResult<>(result.getTotal(), result.getRecords()));
    }

    /**
     * 接单：把「待接单」订单改成「备餐中」。
     */
    @PostMapping("/orders/{orderId}/accept")
    public Result<Void> acceptOrder(@PathVariable("orderId") Long orderId) {
        orderService.acceptOrder(orderId);
        return Result.ok("已接单", null);
    }

    /**
     * 出餐：把「备餐中」订单改成「已出餐」。
     */
    @PostMapping("/orders/{orderId}/serve")
    public Result<Void> serveOrder(@PathVariable("orderId") Long orderId) {
        orderService.serveOrder(orderId);
        return Result.ok("已出餐", null);
    }

    /**
     * 完成：把「已出餐」订单改成「已完成」。
     */
    @PostMapping("/orders/{orderId}/complete")
    public Result<Void> completeOrder(@PathVariable("orderId") Long orderId) {
        orderService.completeOrder(orderId);
        return Result.ok("已完成", null);
    }

    /**
     * 查询订单详情（订单主体 + 明细）。
     */
    @GetMapping("/orders/{orderId}")
    public Result<OrderDetailVO> getOrderById(@PathVariable("orderId") Long orderId) {
        OrderDetailVO result = orderService.getOrderDetail(orderId);
        return Result.ok("已获取编号为 " + orderId + " 的订单的详细信息", result);
    }

    /**
     * 查看当前员工负责窗口的消费记录（已支付订单）。
     * <p>
     * 员工编号从 token 解析，返回其窗口所有已支付订单的支付信息。
     */
    @GetMapping("/payment-records")
    public Result<List<PaymentRecordVO>> getPaymentRecords() {
        Long empId = StpUtil.getLoginIdAsLong();
        return Result.ok("已获取消费记录", employeeService.getPaymentRecord(empId));
    }
}
