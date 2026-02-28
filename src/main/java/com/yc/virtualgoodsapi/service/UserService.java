package com.yc.virtualgoodsapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yc.virtualgoodsapi.dto.UserLoginDTO;
import com.yc.virtualgoodsapi.entity.User;

import java.math.BigDecimal;

// 继承 IService，获取 MyBatis-Plus 提供的更强大的业务层通用方法（如批处理）
public interface UserService extends IService<User> {

    // 新增登录方法，成功后返回 Token 字符串
    String login(UserLoginDTO loginDTO);

    /**
     * 账户充值
     * @param userId 用户ID
     * @param amount 充值金额
     */
    void recharge(Long userId, BigDecimal amount);
}
