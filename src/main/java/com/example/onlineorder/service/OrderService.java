package com.example.onlineorder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.onlineorder.common.constant.OrderStatusEnum;
import com.example.onlineorder.pojo.DTO.order.CancelOrderDTO;
import com.example.onlineorder.pojo.DTO.order.CreateOrderDTO;
import com.example.onlineorder.pojo.DTO.order.PayOrderDTO;
import com.example.onlineorder.pojo.VO.admin.StatisticsVO;
import com.example.onlineorder.pojo.VO.admin.TopDishVO;
import com.example.onlineorder.pojo.VO.order.OrderDetailVO;
import com.example.onlineorder.pojo.VO.order.OrderVO;
import com.example.onlineorder.pojo.VO.order.PaymentRecordVO;
import com.example.onlineorder.pojo.entity.Order;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderService {

    /**
     * 分页查询指定窗口列表的订单，可按状态筛选。
     *
     * @param page      页码（从 1 开始）
     * @param size      每页条数
     * @param status    订单状态（null 表示不筛选）
     * @param windowIds 窗口编号列表
     * @return 订单分页结果
     */
    Page<Order> listOrdersWithStatus(long page, long size, OrderStatusEnum status, List<Long> windowIds);

    /**
     * 接单：把「待接单」订单改成「备餐中」。
     *
     * @param orderId 订单编号
     */
    void acceptOrder(Long orderId);

    /**
     * 出餐：把「备餐中」订单改成「已出餐」。
     *
     * @param orderId 订单编号
     */
    void serveOrder(Long orderId);

    /**
     * 完成：把「已出餐」订单改成「已完成」。
     *
     * @param orderId 订单编号
     */
    void completeOrder(Long orderId);

    /**
     * 下单（6 号接口）。
     * <p>
     * 校验顾客、窗口、菜品与库存，按规则计算折扣，扣减库存后写入订单与明细。
     *
     * @param dto 下单请求体
     * @return 新建的订单信息
     */
    OrderVO createOrder(CreateOrderDTO dto);

    /**
     * 支付订单（7 号接口）。
     *
     * @param orderId 订单编号
     * @param dto     支付请求体（顾客编号 + 支付方式）
     * @return 支付后的订单信息
     */
    OrderVO payOrder(Long orderId, PayOrderDTO dto);

    /**
     * 取消订单（8 号接口）。
     * <p>
     * 只有「待接单」的订单可以取消，取消后回补库存。
     *
     * @param orderId 订单编号
     * @param dto     取消请求体（顾客编号）
     * @return 取消后的订单信息
     */
    OrderVO cancelOrder(Long orderId, CancelOrderDTO dto);

    /**
     * 查询订单详情（订单主体 + 明细列表）。
     *
     * @param orderId 订单编号
     * @return 订单详情（含明细）
     */
    OrderDetailVO getOrderDetail(Long orderId);

    /**
     * 我的订单列表（9 号接口）。
     * <p>
     * 按顾客编号查订单，可按状态筛选，按下单时间倒序分页。
     *
     * @param customerId 顾客编号
     * @param page       页码（从 1 开始）
     * @param size       每页条数
     * @param status     订单状态（null 表示不筛选）
     * @return 订单分页结果（不含明细）
     */
    Page<OrderVO> listCustomerOrders(Long customerId, long page, long size, OrderStatusEnum status);

    /**
     * 我的订单详情（10 号接口）。
     * <p>
     * 只能查自己的订单，查别人的会抛业务异常。
     *
     * @param customerId 顾客编号
     * @param orderId    订单编号
     * @return 订单主体 + 明细列表
     */
    OrderDetailVO getCustomerOrderDetail(Long customerId, Long orderId);

    /**
     * 我的消费记录（11 号接口）。
     * <p>
     * 只返回已支付（paid_at 非空）的订单，按支付时间倒序。
     *
     * @param customerId 顾客编号
     * @return 支付记录列表
     */
    List<PaymentRecordVO> listCustomerPaymentRecords(Long customerId);

    /**
     * 综合统计：营业额、订单总数、完成率（支持按时间范围筛选）。
     *
     * @param startTime 起始时间（null 表示不限）
     * @param endTime   结束时间（null 表示不限）
     * @return 统计结果
     */
    StatisticsVO getStatistics(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 菜品销量排行：按销量取前 N 名。
     *
     * @param limit 返回的菜品数量
     * @return 销量排行列表
     */
    List<TopDishVO> getTopDishes(int limit);
}
