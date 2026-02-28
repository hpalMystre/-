package com.yc.virtualgoodsapi.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 核心配置类
 */
@Configuration // 告诉 Spring 这是一个配置类，项目启动时会加载它
public class MybatisPlusConfig {

    @Bean // 将这个方法返回的对象放入 Spring 容器中
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 添加分页插件，并明确指明我们的数据库是 MySQL
        // 面试考点：不同数据库的分页方言不同（MySQL是LIMIT，Oracle是ROWNUM），这里配置好后，MP会自动帮我们拼接底层SQL
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}