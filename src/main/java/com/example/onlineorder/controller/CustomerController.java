package com.example.onlineorder.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.onlineorder.common.PageResult;
import com.example.onlineorder.common.Result;
import com.example.onlineorder.common.constant.OrderStatusEnum;
import com.example.onlineorder.pojo.VO.order.OrderDetailVO;
import com.example.onlineorder.pojo.VO.order.OrderVO;
import com.example.onlineorder.pojo.VO.order.PaymentRecordVO;
import com.example.onlineorder.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 顾客端「我的」相关接口，统一前缀 /api/customer。
 * <p>
 * 覆盖接口清单里的 9（我的订单列表）、10（我的订单详情）、11（我的消费记录）。
 * <p>
 * 身份说明：2 号接口（顾客微信登录）尚未实现，顾客拿不到 Sa-Token 的 token，
 * 所以这三个接口暂时用请求参数 customerId 标识顾客，并已在
 * {@code SaTokenConfigure} 中放行这三个路径。
 * 等顾客登录做好后，应改为从 {@code StpUtil.getLoginIdAsLong()} 取顾客编号、
 * 删除那几条放行配置，并补上「顾客」角色校验。
 */
@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @Resource
    private OrderService orderService;

    /**
     * 我的订单列表（9 号接口）。
     * <p>
     * 请求示例：GET /api/customer/orders?customerId=1&amp;page=1&amp;size=10&amp;status=3
     * <p>
     * status 不传表示查全部状态（0 待接单 1 备餐中 2 已出餐 3 已完成 4 已取消）。
     * 列表只返回订单主体，不含明细，明细请调下面的详情接口。
     */
    @GetMapping("/orders")
    public Result<PageResult<OrderVO>> myOrders(@RequestParam("customerId") Long customerId,
                                                @RequestParam(value = "page", defaultValue = "1") long page,
                                                @RequestParam(value = "size", defaultValue = "10") long size,
                                                @RequestParam(value = "status", required = false) OrderStatusEnum status) {
        Page<OrderVO> result = orderService.listCustomerOrders(customerId, page, size, status);
        return Result.ok("成功获取我的订单列表", new PageResult<>(result.getTotal(), result.getRecords()));
    }

    /**
     * 我的订单详情（10 号接口）。
     * <p>
     * 请求示例：GET /api/customer/orders/1?customerId=1
     * 返回订单主体（含状态）和该订单的全部明细。
     * 只能查自己的订单，查别人的会返回「只能操作自己的订单」。
     */
    @GetMapping("/orders/{orderId}")
    public Result<OrderDetailVO> myOrderDetail(@RequestParam("customerId") Long customerId,
                                               @PathVariable("orderId") Long orderId) {
        return Result.ok("已获取编号为 " + orderId + " 的订单详情",
                orderService.getCustomerOrderDetail(customerId, orderId));
    }

    /**
     * 我的消费记录（11 号接口）。
     * <p>
     * 请求示例：GET /api/customer/payment-records?customerId=1
     * 只返回已支付（paid_at 非空）的订单，按支付时间倒序。
     */
    @GetMapping("/payment-records")
    public Result<List<PaymentRecordVO>> myPaymentRecords(@RequestParam("customerId") Long customerId) {
        return Result.ok("已获取我的消费记录", orderService.listCustomerPaymentRecords(customerId));
    }
}
