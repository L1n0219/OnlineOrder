package com.example.onlineorder.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.onlineorder.common.constant.DiscountStatusEnum;
import com.example.onlineorder.common.constant.DishStatusEnum;
import com.example.onlineorder.common.constant.OrderStatusEnum;
import com.example.onlineorder.common.exception.BusinessException;
import com.example.onlineorder.mapper.*;
import com.example.onlineorder.pojo.DTO.order.CancelOrderDTO;
import com.example.onlineorder.pojo.DTO.order.CreateOrderDTO;
import com.example.onlineorder.pojo.DTO.order.OrderItemDTO;
import com.example.onlineorder.pojo.DTO.order.PayOrderDTO;
import com.example.onlineorder.pojo.VO.admin.StatisticsVO;
import com.example.onlineorder.pojo.VO.admin.TopDishVO;
import com.example.onlineorder.pojo.VO.order.OrderDetailVO;
import com.example.onlineorder.pojo.VO.order.OrderItemVO;
import com.example.onlineorder.pojo.VO.order.OrderVO;
import com.example.onlineorder.pojo.VO.order.PaymentRecordVO;
import com.example.onlineorder.pojo.entity.*;
import com.example.onlineorder.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderServiceImpl implements OrderService {
    @Resource
    private OrderMapper orderMapper;

    @Resource
    private PickupWindowMapper pickupWindowMapper;

    @Resource
    private CustomerMapper customerMapper;

    @Resource
    private DishMapper dishMapper;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private DiscountRuleMapper discountRuleMapper;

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
     * 查询订单详情：订单主体 + 订单明细。
     * <p>
     * 先复用越权校验方法拿订单（防越权、避免重复查），
     * 再按订单编号查明细列表，组装成 OrderDetailVO 返回。
     */
    @Override
    public OrderDetailVO getOrderDetail(Long orderId) {
        Order order = checkOrderBelongsToCurrentEmployee(orderId);
        List<OrderItemVO> items = orderItemMapper.selectOrderItemsWithDishName(orderId);
        OrderDetailVO orderDetailVO = new OrderDetailVO();
        orderDetailVO.setOrder(order);
        orderDetailVO.setOrderItems(items);
        return orderDetailVO;
    }

    /**
     * 我的订单列表（9 号接口）。
     * <p>
     * 按顾客编号查订单，可按状态筛选；排序用「下单时间倒序 + 订单编号倒序」，
     * 保证同一秒下单的多笔订单分页也不会乱序。
     * 列表只返回订单主体，不查明细（items 为 null），避免 N+1 查询。
     */
    @Override
    public Page<OrderVO> listCustomerOrders(Long customerId, long page, long size, OrderStatusEnum status) {
        if (customerId == null) {
            throw new BusinessException("顾客编号不能为空");
        }
        // 分页参数兜底：页码最小 1，每页条数限制在 [1, 100] 之间
        page = Math.max(page, 1);
        size = size < 1 ? 10 : size;
        size = Math.min(size, 100);

        Page<Order> orderPage = orderMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getCustomerId, customerId)
                        .eq(status != null, Order::getStatus, status)
                        .orderByDesc(Order::getCreateTime)
                        .orderByDesc(Order::getOrderId));

        // 实体 -> VO（列表不需要明细，折扣规则也传 null；完整信息走详情接口）
        Page<OrderVO> voPage = new Page<>(orderPage.getCurrent(), orderPage.getSize(), orderPage.getTotal());
        voPage.setRecords(orderPage.getRecords().stream()
                .map(o -> toVO(o, null, null))
                .toList());
        return voPage;
    }

    /**
     * 我的订单详情（10 号接口）。
     * <p>
     * 先校验订单归属（不是自己的直接抛异常），再查明细组装成 OrderDetailVO。
     */
    @Override
    public OrderDetailVO getCustomerOrderDetail(Long customerId, Long orderId) {
        if (customerId == null) {
            throw new BusinessException("顾客编号不能为空");
        }
        Order order = requireOwnOrder(orderId, customerId);
        OrderDetailVO orderDetailVO = new OrderDetailVO();
        orderDetailVO.setOrder(order);
        orderDetailVO.setOrderItems(orderItemMapper.selectOrderItemsWithDishName(orderId));
        return orderDetailVO;
    }

    /**
     * 我的消费记录（11 号接口）。
     * <p>
     * 只取已支付（paid_at 非空）的订单，按支付时间倒序，映射成支付记录 VO。
     */
    @Override
    public List<PaymentRecordVO> listCustomerPaymentRecords(Long customerId) {
        if (customerId == null) {
            throw new BusinessException("顾客编号不能为空");
        }
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getCustomerId, customerId)
                .isNotNull(Order::getPaidTime)
                .orderByDesc(Order::getPaidTime));
        return orders.stream()
                .map(o -> {
                    PaymentRecordVO paymentRecordVO = new PaymentRecordVO();
                    paymentRecordVO.setOrderId(o.getOrderId());
                    paymentRecordVO.setPaidAt(o.getPaidTime());
                    paymentRecordVO.setPayableAmount(o.getPayableAmount());
                    paymentRecordVO.setPayMethod(o.getPayMethod());
                    return paymentRecordVO;
                })
                .toList();
    }

    /**
     * 下单（6 号接口）。
     * <p>
     * 流程：校验顾客/窗口 → 合并重复菜品 → 逐项校验菜品状态与库存并算原价 →
     * 匹配折扣规则算实付 → 扣库存（带条件，防超卖）→ 写主单与明细。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(CreateOrderDTO dto) {
        // 1. 顾客、窗口必须存在（orders 表对这两列有外键）
        Customer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new BusinessException("顾客不存在：" + dto.getCustomerId());
        }
        PickupWindow window = pickupWindowMapper.selectById(dto.getWindowId());
        if (window == null) {
            throw new BusinessException("取餐窗口不存在：" + dto.getWindowId());
        }

        // 2. 合并重复菜品：order_item 有 UNIQUE(order_id, dish_id)，同一菜品只能有一行
        Map<Long, Integer> merged = new LinkedHashMap<>();
        for (OrderItemDTO item : dto.getItems()) {
            merged.merge(item.getDishId(), item.getQuantity(), Integer::sum);
        }
        if (merged.isEmpty()) {
            throw new BusinessException("订单明细不能为空");
        }

        // 3. 逐项校验并累计原价
        List<Dish> dishes = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : merged.entrySet()) {
            Dish dish = dishMapper.selectById(entry.getKey());
            if (dish == null) {
                throw new BusinessException("菜品不存在：" + entry.getKey());
            }
            if (dish.getStatus() != DishStatusEnum.ON_SALE) {
                throw new BusinessException("菜品已下架：" + dish.getName());
            }
            int quantity = entry.getValue();
            int stock = dish.getStock() == null ? 0 : dish.getStock();
            if (stock < quantity) {
                throw new BusinessException("库存不足：" + dish.getName() + "，剩余 " + stock + " 份");
            }
            total = total.add(dish.getPrice().multiply(BigDecimal.valueOf(quantity)));
            dishes.add(dish);
        }
        total = total.setScale(2, RoundingMode.HALF_UP);

        // 4. 折扣：传了 ruleId 就用指定的，否则自动匹配当前最优规则
        DiscountRule rule = resolveDiscountRule(dto.getDiscountRuleId(), total);
        BigDecimal payable = total;
        if (rule != null) {
            payable = total.multiply(rule.getDiscountRate()).setScale(2, RoundingMode.HALF_UP);
        }

        // 5. 扣库存：WHERE stock >= 数量，影响行数为 0 说明被别人抢先买走了
        int index = 0;
        for (Map.Entry<Long, Integer> entry : merged.entrySet()) {
            int rows = dishMapper.update(null, new LambdaUpdateWrapper<Dish>()
                    .setSql("stock = stock - " + entry.getValue())
                    .eq(Dish::getDishId, entry.getKey())
                    .ge(Dish::getStock, entry.getValue()));
            if (rows != 1) {
                throw new BusinessException("库存不足：" + dishes.get(index).getName());
            }
            index++;
        }

        // 6. 写主单：新订单状态是「待接单」，还未支付（pay_method / paid_at 为空）
        Order order = new Order();
        order.setCustomerId(dto.getCustomerId());
        order.setWindowId(dto.getWindowId());
        order.setTableNo(dto.getTableNo());
        order.setStatus(OrderStatusEnum.WAIT_FOR_COMMIT);
        order.setTotalAmount(total);
        order.setPayableAmount(payable);
        order.setDiscountRuleId(rule == null ? null : rule.getRuleId());
        orderMapper.insert(order);
        // 回查一次，取到数据库生成的 created_at 默认值（否则返回体里下单时间是 null）
        order = orderMapper.selectById(order.getOrderId());

        // 7. 写明细：单价用快照，之后菜品调价不影响历史订单
        List<OrderItemVO> itemVOs = new ArrayList<>();
        index = 0;
        for (Map.Entry<Long, Integer> entry : merged.entrySet()) {
            Dish dish = dishes.get(index++);
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getOrderId());
            orderItem.setDishId(dish.getDishId());
            orderItem.setQuantity(entry.getValue());
            orderItem.setPriceSnapshot(dish.getPrice());
            orderItemMapper.insert(orderItem);
            itemVOs.add(toItemVO(dish, entry.getValue(), dish.getPrice()));
        }

        return toVO(order, rule, itemVOs);
    }

    /**
     * 支付订单（7 号接口）。
     * <p>
     * 只允许支付「自己的、未取消、未支付」的订单；支付后状态仍是待接单，等员工接单。
     */
    @Override
    public OrderVO payOrder(Long orderId, PayOrderDTO dto) {
        Order order = requireOwnOrder(orderId, dto.getCustomerId());

        if (order.getStatus() == OrderStatusEnum.CANCELLED) {
            throw new BusinessException("订单已取消，无法支付");
        }
        if (order.getPayMethod() != null) {
            throw new BusinessException("订单已支付，请勿重复支付");
        }

        order.setPayMethod(dto.getPayMethod());
        order.setPaidTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return buildVO(order);
    }

    /**
     * 取消订单（8 号接口）。
     * <p>
     * 只有「待接单」的订单可以取消（出餐后就不该再取消），取消时把每项数量回补到库存。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO cancelOrder(Long orderId, CancelOrderDTO dto) {
        Order order = requireOwnOrder(orderId, dto.getCustomerId());

        if (order.getStatus() == OrderStatusEnum.CANCELLED) {
            throw new BusinessException("订单已取消，请勿重复操作");
        }
        if (order.getStatus() != OrderStatusEnum.WAIT_FOR_COMMIT) {
            throw new BusinessException("只有「待接单」的订单可以取消，当前状态："
                    + order.getStatus().getDescription());
        }

        // 回补库存
        for (OrderItem item : listItems(orderId)) {
            dishMapper.update(null, new LambdaUpdateWrapper<Dish>()
                    .setSql("stock = stock + " + item.getQuantity())
                    .eq(Dish::getDishId, item.getDishId()));
        }

        order.setStatus(OrderStatusEnum.CANCELLED);
        orderMapper.updateById(order);
        return buildVO(order);
    }

    // ==================== 私有工具方法 ====================

    /** 查出订单并校验存在性与归属 */
    private Order requireOwnOrder(Long orderId, Long customerId) {
        if (orderId == null) {
            throw new BusinessException("订单编号不能为空");
        }
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在：" + orderId);
        }
        if (!Objects.equals(order.getCustomerId(), customerId)) {
            throw new BusinessException("只能操作自己的订单");
        }
        return order;
    }

    /**
     * 解析要用的折扣规则。
     * <p>
     * 传了 ruleId 就校验这一条是否可用；没传则自动挑选「满足门槛、在有效期内、折扣力度最大」的一条。
     */
    private DiscountRule resolveDiscountRule(Long ruleId, BigDecimal total) {
        LocalDateTime now = LocalDateTime.now();

        // Swagger 生成的示例里 Long 字段会默认填 0，这里把 0 视为「不指定规则」，走自动匹配
        if (ruleId != null && ruleId <= 0) {
            ruleId = null;
        }

        if (ruleId != null) {
            DiscountRule rule = discountRuleMapper.selectById(ruleId);
            if (rule == null) {
                throw new BusinessException("折扣规则不存在：" + ruleId);
            }
            if (rule.getStatus() != DiscountStatusEnum.ENABLED) {
                throw new BusinessException("折扣规则已停用：" + rule.getRuleName());
            }
            if (rule.getThreshold() != null && total.compareTo(rule.getThreshold()) < 0) {
                throw new BusinessException("未达到折扣门槛（满 " + rule.getThreshold() + " 元）：" + rule.getRuleName());
            }
            if (rule.getStartTime() != null && now.isBefore(rule.getStartTime())) {
                throw new BusinessException("折扣规则尚未生效：" + rule.getRuleName());
            }
            if (rule.getEndTime() != null && now.isAfter(rule.getEndTime())) {
                throw new BusinessException("折扣规则已过期：" + rule.getRuleName());
            }
            return rule;
        }

        // 自动匹配：门槛已满、状态启用、在有效期内，取折扣率（实付比例）最低的一条
        return discountRuleMapper.selectOne(new LambdaQueryWrapper<DiscountRule>()
                .eq(DiscountRule::getStatus, DiscountStatusEnum.ENABLED)
                .le(DiscountRule::getThreshold, total)
                .and(w -> w.isNull(DiscountRule::getStartTime).or().le(DiscountRule::getStartTime, now))
                .and(w -> w.isNull(DiscountRule::getEndTime).or().ge(DiscountRule::getEndTime, now))
                .orderByAsc(DiscountRule::getDiscountRate)
                .last("LIMIT 1"));
    }

    /** 查询订单明细 */
    private List<OrderItem> listItems(Long orderId) {
        return orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
    }

    /** 组装单品返回结构 */
    private OrderItemVO toItemVO(Dish dish, Integer quantity, BigDecimal unitPrice) {
        OrderItemVO vo = new OrderItemVO();
        vo.setDishId(dish.getDishId());
        vo.setDishName(dish.getName());
        vo.setQuantity(quantity);
        vo.setUnitPrice(unitPrice);
        vo.setSubtotal(unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP));
        return vo;
    }

    /** 用订单 + 明细组装返回值 */
    private OrderVO buildVO(Order order) {
        List<OrderItemVO> itemVOs = new ArrayList<>();
        for (OrderItem item : listItems(order.getOrderId())) {
            Dish dish = dishMapper.selectById(item.getDishId());
            OrderItemVO vo = new OrderItemVO();
            vo.setDishId(item.getDishId());
            vo.setDishName(dish == null ? null : dish.getName());
            vo.setQuantity(item.getQuantity());
            vo.setUnitPrice(item.getPriceSnapshot());
            vo.setSubtotal(item.getPriceSnapshot().multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP));
            itemVOs.add(vo);
        }
        DiscountRule rule = order.getDiscountRuleId() == null
                ? null : discountRuleMapper.selectById(order.getDiscountRuleId());
        return toVO(order, rule, itemVOs);
    }

    /** 最终组装 */
    private OrderVO toVO(Order order, DiscountRule rule, List<OrderItemVO> items) {
        OrderVO vo = new OrderVO();
        vo.setOrderId(order.getOrderId());
        vo.setCustomerId(order.getCustomerId());
        vo.setWindowId(order.getWindowId());
        vo.setTableNo(order.getTableNo());
        vo.setStatus(order.getStatus() == null ? null : order.getStatus().getCode());
        vo.setStatusDesc(order.getStatus() == null ? null : order.getStatus().getDescription());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setPayableAmount(order.getPayableAmount());
        vo.setDiscountRuleId(order.getDiscountRuleId());
        vo.setDiscountRuleName(rule == null ? null : rule.getRuleName());
        vo.setPayMethod(order.getPayMethod() == null ? null : order.getPayMethod().getCode());
        vo.setPayMethodDesc(order.getPayMethod() == null ? null : order.getPayMethod().getDescription());
        vo.setPaidTime(order.getPaidTime());
        vo.setCreateTime(order.getCreateTime());
        vo.setItems(items);
        return vo;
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

    /**
     * 综合统计：营业额、订单总数、完成率（支持按时间范围筛选）。
     * <p>
     * 营业额/订单数/完成数由 Mapper 的聚合 SQL 算出，完成率在这里按
     * 「完成数 / 订单总数」计算，订单总数为 0 时返回 0，避免除零。
     */
    @Override
    public StatisticsVO getStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        StatisticsVO vo = orderMapper.statistics(startTime, endTime);

        long total = vo.getOrderCount() == null ? 0L : vo.getOrderCount();
        long finishedCount = vo.getFinishedCount() == null ? 0L : vo.getFinishedCount();
        vo.setCompletionRate(total == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(finishedCount)
                .divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP));
        return vo;
    }

    /**
     * 菜品销量排行：按销量取前 N 名（直接复用 OrderItemMapper 的联查 SQL）。
     */
    @Override
    public List<TopDishVO> getTopDishes(int limit) {
        return orderItemMapper.topDishes(limit);
    }
}
