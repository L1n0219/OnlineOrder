package com.example.onlineorder.controller;

import com.example.onlineorder.common.Result;
import com.example.onlineorder.pojo.entity.PickupWindow;
import com.example.onlineorder.service.WindowService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 取餐窗口公开接口，统一前缀 /api/windows。
 * <p>
 * 供顾客点餐时选择取餐窗口；该路径已在 SaTokenConfigure 中放行，无需登录。
 */
@RestController
@RequestMapping("/api/windows")
public class WindowController {

    @Resource
    private WindowService windowService;

    /**
     * 获取全部取餐窗口（无分页）。
     */
    @GetMapping
    public Result<List<PickupWindow>> listWindows() {
        return Result.ok("成功获取取餐窗口列表", windowService.listAll());
    }
}
