package com.yc.virtualgoodsapi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@EnableScheduling
@SpringBootApplication(exclude = {org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class})
@MapperScan("com.yc.virtualgoodsapi.mapper")
public class VirtualGoodsApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(VirtualGoodsApiApplication.class, args);
    }

}
