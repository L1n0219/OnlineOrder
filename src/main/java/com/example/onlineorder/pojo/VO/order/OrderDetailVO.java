package com.example.onlineorder.pojo.VO.order;

import com.example.onlineorder.pojo.entity.Order;
import lombok.Data;

import java.util.List;

/**
 * 订单详情视图对象。
 * <p>
 * 同时包含订单主体和该订单的所有明细，供订单详情接口一次返回，
 * 前端不用分别调「订单」和「明细」两个接口。
 */
@Data
public class OrderDetailVO {

    /** 订单主体 */
    private Order order;

    /** 订单明细列表 */
    private List<OrderItemVO> orderItems;
}
