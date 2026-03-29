package com.yc.virtualgoodsapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yc.virtualgoodsapi.dto.UserLoginDTO;
import com.yc.virtualgoodsapi.entity.User;

import java.math.BigDecimal;

public interface UserService extends IService<User> {

    /**
     * 用户登录，成功后返回 JWT Token 字符串
     */
    String login(UserLoginDTO loginDTO);

    /**
     * 账户充值
     */
    void recharge(Long userId, BigDecimal amount);
}
