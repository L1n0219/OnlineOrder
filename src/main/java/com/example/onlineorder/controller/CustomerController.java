package com.example.onlineorder.controller;

import com.example.onlineorder.common.PageResult;
import com.example.onlineorder.common.Result;
import com.example.onlineorder.common.constant.OrderStatusEnum;
import com.example.onlineorder.config.StpCustomerUtil;
import com.example.onlineorder.pojo.VO.order.OrderVO;
import com.example.onlineorder.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 顾客端接口，统一前缀 /api/customer。
 * <p>
 * 覆盖接口清单 9（我的订单列表）、10（我的订单详情）、11（我的消费记录）。
 * 这几个接口由 SaTokenConfigure 里的顾客规则保护：必须用顾客账号体系登录（wx-login 拿到的 token）。
 * 顾客编号一律从 token 里取，不接受前端传入，避免越权查看别人的订单。
 */
@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @Resource
    private OrderService orderService;

    /**
     * 我的订单列表（9 号接口），可按状态筛选，分页返回。
     */
    @GetMapping("/orders")
    public Result<PageResult<OrderVO>> listMyOrders(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size,
                                                    @RequestParam(required = false) OrderStatusEnum status) {
        long customerId = StpCustomerUtil.getLoginIdAsLong();
        return Result.ok("成功获取我的订单列表",
                orderService.listCustomerOrders(customerId, page, size, status));
    }

    /**
     * 我的订单详情（10 号接口），包含状态与菜品明细。
     */
    @GetMapping("/orders/{orderId}")
    public Result<OrderVO> getMyOrder(@PathVariable("orderId") Long orderId) {
        long customerId = StpCustomerUtil.getLoginIdAsLong();
        return Result.ok("成功获取订单详情",
                orderService.getCustomerOrder(customerId, orderId));
    }

    /**
     * 我的消费记录（11 号接口）：只返回已支付的订单。
     */
    @GetMapping("/payment-records")
    public Result<PageResult<OrderVO>> listMyPaymentRecords(@RequestParam(defaultValue = "1") long page,
                                                            @RequestParam(defaultValue = "10") long size) {
        long customerId = StpCustomerUtil.getLoginIdAsLong();
        return Result.ok("成功获取消费记录",
                orderService.listCustomerPaymentRecords(customerId, page, size));
    }
}