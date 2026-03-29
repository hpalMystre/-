package com.yc.virtualgoodsapi.config;

import com.yc.virtualgoodsapi.interceptor.JwtInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 全局配置类
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new JwtInterceptor())
                // 拦截所有 /api/** 路径
                .addPathPatterns("/api/**")
                // 白名单：无需登录即可访问
                .excludePathPatterns(
                        "/api/user/login",      // 登录接口
                        "/api/user/register",   // 注册接口
                        "/api/product/list",    // 游客看商品列表
                        "/doc.html",
                        "/webjars/**",
                        "/v3/api-docs/**",
                        "/swagger-resources/**"
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 让浏览器访问 /images/** 时，自动去 D:/v-shop-images/ 找文件
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:D:/v-shop-images/");
    }
}
