package com.example.onlineorder.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.onlineorder.common.constant.OrderStatusEnum;
import com.example.onlineorder.common.exception.BusinessException;
import com.example.onlineorder.mapper.OrderMapper;
import com.example.onlineorder.mapper.PickupWindowMapper;
import com.example.onlineorder.pojo.entity.Order;
import com.example.onlineorder.pojo.entity.PickupWindow;
import com.example.onlineorder.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class OrderServiceImpl implements OrderService {
    @Resource
    private OrderMapper orderMapper;

    @Resource
    private PickupWindowMapper pickupWindowMapper;

    /**
     * 分页查询指定窗口列表的订单，可按状态筛选。
     * <p>
     * status 为 null 时不筛状态（查全部）；窗口列表为空时直接返回空页。
     */
    @Override
    public Page<Order> listOrdersWithStatus(long page, long size, OrderStatusEnum status, List<Long> windowIds) {
        // 分页参数兜底：页码最小 1，每页条数限制在 [1, 100] 之间
        page = Math.max(page, 1);
        size = size < 1 ? 10 : size;
        size = Math.min(size, 100);

        // 员工没负责任何窗口，直接返回空页，避免生成 "IN ()" 语法错误
        if (windowIds == null || windowIds.isEmpty()) {
            return new Page<>(page, size);
        }

        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>();
        queryWrapper.eq(status != null, Order::getStatus, status)
                .in(Order::getWindowId, windowIds);

        return orderMapper.selectPage(new Page<>(page, size), queryWrapper);
    }

    /**
     * 接单：把「待接单」订单改成「备餐中」。
     * <p>
     * 先校验订单归属当前员工（防越权），再用条件更新（乐观锁）保证并发安全。
     */
    @Override
    public void acceptOrder(Long orderId) {
        // 越权校验 + 判空 + 判存在，返回订单对象
        checkOrderBelongsToCurrentEmployee(orderId);
        // 条件更新（乐观锁 + 状态校验）：只有「待接单」才能接单
        int rows = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getOrderId, orderId)
                .eq(Order::getStatus, OrderStatusEnum.WAIT_FOR_COMMIT)
                .set(Order::getStatus, OrderStatusEnum.PREPARING));
        if (rows == 0) {
            throw new BusinessException("订单已被接单或状态已变化，无法接单");
        }
    }

    /**
     * 出餐：把「备餐中」订单改成「已出餐」。
     * <p>
     * 先校验订单归属当前员工（防越权），再用条件更新（乐观锁）保证并发安全。
     */
    @Override
    public void serveOrder(Long orderId) {
        checkOrderBelongsToCurrentEmployee(orderId);
        // 条件更新（乐观锁 + 状态校验）：只有「备餐中」才能出餐
        int rows = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getOrderId, orderId)
                .eq(Order::getStatus, OrderStatusEnum.PREPARING)
                .set(Order::getStatus, OrderStatusEnum.READY));
        if (rows == 0) {
            throw new BusinessException("订单已出餐或状态已变化，无法出餐");
        }
    }

    /**
     * 完成：把「已出餐」订单改成「已完成」。
     * <p>
     * 先校验订单归属当前员工（防越权），再用条件更新（乐观锁）保证并发安全。
     */
    @Override
    public void completeOrder(Long orderId) {
        checkOrderBelongsToCurrentEmployee(orderId);
        // 条件更新（乐观锁 + 状态校验）：只有「已出餐」才能完成
        int rows = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getOrderId, orderId)
                .eq(Order::getStatus, OrderStatusEnum.READY)
                .set(Order::getStatus, OrderStatusEnum.COMPLETED));
        if (rows == 0) {
            throw new BusinessException("订单已完成或状态已变化，无法完成");
        }
    }

    /**
     * 校验订单是否属于当前登录员工负责的窗口，防止越权操作别人的订单。
     * <p>
     * 流程：拿当前员工编号 → 查订单 → 查订单所属窗口 → 比对窗口的负责员工。
     * 订单不存在、窗口不存在、或窗口不属于当前员工，都会抛业务异常。
     *
     * @param orderId 订单编号
     * @return 订单对象（供调用方复用，避免重复查询）
     */
    private Order checkOrderBelongsToCurrentEmployee(Long orderId) {
        if (orderId == null) {
            throw new BusinessException("订单编号不能为空");
        }
        Long currentEmpId = StpUtil.getLoginIdAsLong();
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("未找到编号为 " + orderId + " 的订单");
        }
        PickupWindow window = pickupWindowMapper.selectById(order.getWindowId());
        if (window == null || !Objects.equals(window.getEmployeeId(), currentEmpId)) {
            throw new BusinessException("无权操作其他窗口的订单");
        }
        return order;
    }
}
