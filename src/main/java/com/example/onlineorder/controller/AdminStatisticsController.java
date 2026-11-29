package com.example.onlineorder.controller;

import com.example.onlineorder.common.Result;
import com.example.onlineorder.pojo.VO.admin.StatisticsVO;
import com.example.onlineorder.pojo.VO.admin.TopDishVO;
import com.example.onlineorder.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理员-统计数据接口，统一前缀 /api/admin/statistics。
 * <p>
 * 该路径下的接口会被 Sa-Token 拦截器要求「登录 + admin 角色」。
 */
@RestController
@RequestMapping("/api/admin/statistics")
public class AdminStatisticsController {

    @Resource
    private OrderService orderService;

    /**
     * 综合统计：营业额、订单总数、完成率（支持按时间范围筛选）。
     * <p>
     * startTime/endTime 可选，不传则统计全部；格式 yyyy-MM-dd HH:mm:ss。
     */
    @GetMapping("/overview")
    public Result<StatisticsVO> getStatistics(
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.ok("获取统计成功", orderService.getStatistics(startTime, endTime));
    }

    /**
     * 菜品销量排行：按销量取前 N 名。
     */
    @GetMapping("/top-dishes")
    public Result<List<TopDishVO>> getTopDishes(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok("已获取销量排名前 " + limit + " 位的菜品", orderService.getTopDishes(limit));
    }
}
