package com.yc.virtualgoodsapi.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yc.virtualgoodsapi.dto.UserLoginDTO;
import com.yc.virtualgoodsapi.entity.User;
import com.yc.virtualgoodsapi.mapper.UserMapper;
import com.yc.virtualgoodsapi.service.UserService;
import com.yc.virtualgoodsapi.utils.JwtUtils;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

@Override
public String login(UserLoginDTO loginDTO) {
    // 1. 使用 MyBatis-Plus 的条件构造器，去数据库里查这个用户名
    LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(User::getUsername, loginDTO.getUsername());
    User user = this.getOne(wrapper);

    // 2. 校验账号是否存在
    if (user == null) {
        // 这里抛出的异常，会被咱们之前写的 GlobalExceptionHandler 拦截，返回 400 给前端
        throw new IllegalArgumentException("用户名或密码错误");
    }

    // 3. 校验密码
    // 面试注意：企业真实开发中密码都是用 BCrypt 强加密存储的。这里为了你方便直接在数据库里插数据测试，先用明文比对。
    if (!encoder.matches(loginDTO.getPassword(), user.getPassword())) {
        throw new RuntimeException("用户名或密码错误");
    }

    // 4. 账号密码全对，调用咱们写的工具类"发牌"！
    return JwtUtils.generateToken(user.getUserId(), user.getUsername());
}


    @Override
    public void recharge(Long userId, BigDecimal amount) {
        // 1. 基本校验：充值金额必须大于0
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0哦！");
        }

        // 2. 查出当前用户
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在！");
        }

        // 3. 计算新余额：当前余额 + 充值金额
        // 🔥 面试官必问：为什么用 BigDecimal 而不用 Double？
        // 你的回答：Double 存在精度丢失问题，涉及金钱必须用 BigDecimal！
        BigDecimal newBalance = user.getBalance().add(amount);
        user.setBalance(newBalance);

        // 4. 更新数据库
        this.updateById(user);
    }
}
