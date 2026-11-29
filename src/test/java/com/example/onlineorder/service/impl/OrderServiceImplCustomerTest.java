package com.example.onlineorder.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.onlineorder.common.constant.OrderStatusEnum;
import com.example.onlineorder.common.constant.PayMethodEnum;
import com.example.onlineorder.common.exception.BusinessException;
import com.example.onlineorder.mapper.CustomerMapper;
import com.example.onlineorder.mapper.DishMapper;
import com.example.onlineorder.mapper.DiscountRuleMapper;
import com.example.onlineorder.mapper.OrderItemMapper;
import com.example.onlineorder.mapper.OrderMapper;
import com.example.onlineorder.mapper.PickupWindowMapper;
import com.example.onlineorder.pojo.VO.order.OrderDetailVO;
import com.example.onlineorder.pojo.VO.order.OrderItemVO;
import com.example.onlineorder.pojo.VO.order.OrderVO;
import com.example.onlineorder.pojo.VO.order.PaymentRecordVO;
import com.example.onlineorder.pojo.entity.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 顾客端 9/10/11 号接口的业务逻辑单测（纯 Mockito，不连数据库）。
 * <p>
 * 覆盖：列表映射与分页兜底、详情归属校验、消费记录映射。
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceImplCustomerTest {

    @Mock
    private OrderMapper orderMapper;
    @Mock
    private PickupWindowMapper pickupWindowMapper;
    @Mock
    private CustomerMapper customerMapper;
    @Mock
    private DishMapper dishMapper;
    @Mock
    private OrderItemMapper orderItemMapper;
    @Mock
    private DiscountRuleMapper discountRuleMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    /** 样例订单：1 号顾客已完成并已支付的一单 */
    private Order paidOrder;

    @BeforeEach
    void setUp() {
        paidOrder = new Order();
        paidOrder.setOrderId(1L);
        paidOrder.setCustomerId(1L);
        paidOrder.setWindowId(1L);
        paidOrder.setTableNo("A01");
        paidOrder.setStatus(OrderStatusEnum.COMPLETED);
        paidOrder.setCreateTime(LocalDateTime.of(2026, 1, 5, 11, 58, 0));
        paidOrder.setTotalAmount(new BigDecimal("24.00"));
        paidOrder.setPayableAmount(new BigDecimal("21.60"));
        paidOrder.setPaidTime(LocalDateTime.of(2026, 1, 5, 12, 1, 20));
        paidOrder.setPayMethod(PayMethodEnum.WECHAT);
    }

    // ==================== 9 号：我的订单列表 ====================

    @Test
    @DisplayName("9 号：实体映射成 OrderVO，列表不带明细")
    void listCustomerOrders_mapsToVo() {
        Page<Order> dbPage = new Page<>(1, 10, 1);
        dbPage.setRecords(List.of(paidOrder));
        when(orderMapper.selectPage(any(Page.class), any())).thenReturn(dbPage);

        Page<OrderVO> result = orderService.listCustomerOrders(1L, 1, 10, null);

        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        OrderVO vo = result.getRecords().get(0);
        assertEquals(1L, vo.getOrderId());
        assertEquals(1L, vo.getCustomerId());
        assertEquals(Integer.valueOf(3), vo.getStatus());
        assertEquals("已完成", vo.getStatusDesc());
        assertEquals("微信", vo.getPayMethodDesc());
        assertEquals(new BigDecimal("21.60"), vo.getPayableAmount());
        assertNull(vo.getItems(), "列表不查明细，items 应为 null");
    }

    @Test
    @DisplayName("9 号：size 超过 100 时截断到 100，页码小于 1 时修正为 1")
    void listCustomerOrders_clampsPaging() {
        Page<Order> dbPage = new Page<>(1, 100, 0);
        dbPage.setRecords(List.of());
        when(orderMapper.selectPage(any(Page.class), any())).thenReturn(dbPage);

        orderService.listCustomerOrders(1L, 0, 1000, OrderStatusEnum.COMPLETED);

        ArgumentCaptor<Page> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(orderMapper).selectPage(pageCaptor.capture(), any());
        assertEquals(100L, pageCaptor.getValue().getSize());
        assertEquals(1L, pageCaptor.getValue().getCurrent());
    }

    @Test
    @DisplayName("9 号：customerId 为空时报业务异常")
    void listCustomerOrders_nullCustomerThrows() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> orderService.listCustomerOrders(null, 1, 10, null));
        assertEquals("顾客编号不能为空", ex.getMessage());
    }

    // ==================== 10 号：我的订单详情 ====================

    @Test
    @DisplayName("10 号：本人订单返回主体 + 明细")
    void getCustomerOrderDetail_ok() {
        when(orderMapper.selectById(1L)).thenReturn(paidOrder);
        OrderItemVO item = new OrderItemVO();
        item.setDishId(1L);
        item.setDishName("番茄炒蛋");
        item.setQuantity(2);
        when(orderItemMapper.selectOrderItemsWithDishName(1L)).thenReturn(List.of(item));

        OrderDetailVO detail = orderService.getCustomerOrderDetail(1L, 1L);

        assertEquals(1L, detail.getOrder().getOrderId());
        assertEquals(1, detail.getOrderItems().size());
        assertEquals("番茄炒蛋", detail.getOrderItems().get(0).getDishName());
    }

    @Test
    @DisplayName("10 号：查别人的订单报越权异常")
    void getCustomerOrderDetail_notOwnerThrows() {
        when(orderMapper.selectById(1L)).thenReturn(paidOrder);   // 订单属于 customer 1

        BusinessException ex = assertThrows(BusinessException.class,
                () -> orderService.getCustomerOrderDetail(2L, 1L));
        assertEquals("只能操作自己的订单", ex.getMessage());
    }

    @Test
    @DisplayName("10 号：订单不存在时报异常")
    void getCustomerOrderDetail_missingThrows() {
        when(orderMapper.selectById(999L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> orderService.getCustomerOrderDetail(1L, 999L));
        assertTrue(ex.getMessage().contains("999"));
    }

    // ==================== 11 号：我的消费记录 ====================

    @Test
    @DisplayName("11 号：已支付订单映射成支付记录")
    void listCustomerPaymentRecords_maps() {
        when(orderMapper.selectList(any())).thenReturn(List.of(paidOrder));

        List<PaymentRecordVO> records = orderService.listCustomerPaymentRecords(1L);

        assertEquals(1, records.size());
        PaymentRecordVO vo = records.get(0);
        assertEquals(1L, vo.getOrderId());
        assertEquals(LocalDateTime.of(2026, 1, 5, 12, 1, 20), vo.getPaidAt());
        assertEquals(new BigDecimal("21.60"), vo.getPayableAmount());
        assertEquals(PayMethodEnum.WECHAT, vo.getPayMethod());
    }

    @Test
    @DisplayName("11 号：customerId 为空时报业务异常")
    void listCustomerPaymentRecords_nullCustomerThrows() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> orderService.listCustomerPaymentRecords(null));
        assertEquals("顾客编号不能为空", ex.getMessage());
    }
}
