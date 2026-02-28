package com.yc.virtualgoodsapi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("智能虚拟商品托管售卖系统 - 接口文档")
                        .version("1.0")
                        .description("基于SpringBoot3+Vue3开发的虚拟商品交易平台后端API")
                        .contact(new Contact().name("杨畅").email("2769193654@qq.com")))
                // --- 下面是新增的 JWT 门禁配置 ---
                .components(new Components()
                        // 规定一个名叫 "Authorization" 的安全协议
                        .addSecuritySchemes("Authorization", new SecurityScheme()
                                .name("Authorization")
                                .type(SecurityScheme.Type.HTTP) // HTTP类型
                                .scheme("bearer") // 规定使用 Bearer Token 规范
                                .bearerFormat("JWT")))
                // 全局生效这个安全协议
                .addSecurityItem(new SecurityRequirement().addList("Authorization"));
    }
}