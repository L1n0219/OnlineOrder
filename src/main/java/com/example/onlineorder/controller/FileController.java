package com.example.onlineorder.controller;

import com.example.onlineorder.common.Result;
import com.example.onlineorder.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传接口，统一前缀 /api/admin/upload。
 * <p>
 * 该路径位于 /api/admin/** 下，会被 Sa-Token 拦截器要求「登录 + admin 角色」，
 * 只有管理员能上传图片。上传后的图片通过 WebConfig 的静态资源映射对外访问。
 */
@RestController
@RequestMapping("/api/admin/upload")
public class FileController {

    /** 图片上传目录（与 WebConfig 的静态资源映射共用同一配置） */
    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    /** 单张图片大小上限：5MB */
    private static final long MAX_SIZE = 5 * 1024 * 1024;

    /**
     * 上传图片。
     * <p>
     * 请求：multipart/form-data，字段名 file；响应：{ "url": "/api/uploads/xxx.jpg" }。
     */
    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("只支持上传图片文件");
        }

        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException("图片大小不能超过 5MB");
        }

        // 用 UUID 生成唯一文件名，保留原始扩展名
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.'));
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + ext;

        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(filename).toFile());
        } catch (IOException e) {
            throw new BusinessException("图片保存失败：" + e.getMessage());
        }

        return Result.ok("上传成功", Map.of("url", "/api/uploads/" + filename));
    }
}
