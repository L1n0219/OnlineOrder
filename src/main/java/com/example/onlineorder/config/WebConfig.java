package com.example.onlineorder.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** 图片上传目录（与 FileController 共用同一配置） */
    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")                     // 1. 对所有接口生效
                .allowedOriginPatterns("*")            // 2. 允许所有来源
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")  // 3. 允许的方法
                .allowedHeaders("*")                   // 4. 允许所有请求头
                .exposedHeaders("satoken")             // 5. 允许前端读取 satoken 这个响应头
                .allowCredentials(true)                // 6. 允许携带 cookie
                .maxAge(3600);                         // 7. 预检请求缓存 1 小时
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverterFactory(new StringToCodeEnumConverterFactory());
    }

    /**
     * 把 /api/uploads/** 映射到本地上传目录，供 &lt;img&gt; 标签直接访问。
     * 用 toUri() 生成 file:/// 形式的绝对路径，避免 Windows 反斜杠导致路径解析失败。
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Paths.get(uploadDir).toAbsolutePath().normalize().toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        registry.addResourceHandler("/api/uploads/**")
                .addResourceLocations(location);
    }
}
