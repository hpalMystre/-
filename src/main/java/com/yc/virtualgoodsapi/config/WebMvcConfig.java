package com.yc.virtualgoodsapi.config;

import com.yc.virtualgoodsapi.interceptor.JwtInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 全局配置类 (给系统分配拦截规则)
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 把我们刚刚写的保安安排上岗
        registry.addInterceptor(new JwtInterceptor())
                // 1. 拦截哪些路径？ (/** 代表拦截 /api 下的所有的请求)
                .addPathPatterns("/api/**")
                
                // 2. 排除哪些路径？ (白名单：这些接口不登录也能访问)
                .excludePathPatterns(
                        "/api/user/login",     // 登录接口自己肯定不能拦截，不然死循环了
                        "/api/product/list",   // 游客也能看商品列表
                        "/doc.html",           // 排除 Knife4j 接口文档相关路径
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