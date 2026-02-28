package com.yc.virtualgoodsapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yc.virtualgoodsapi.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper// 将这个接口交给 Spring 容器管理，底层会通过动态代理生成实现类
public interface UserMapper extends BaseMapper<User> {
// 继承了 BaseMapper 后，MyBatis-Plus 自动帮你实现了基本的 CRUD (增删改查)
    // 例如 insert(), selectById(), updateById() 等，不需要手写 SQL 了！
    // 复杂的 SQL 我们以后可以在这里自己手写定义。

}
