package com.yc.virtualgoodsapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yc.virtualgoodsapi.dto.UserLoginDTO;
import com.yc.virtualgoodsapi.entity.User;
import com.yc.virtualgoodsapi.mapper.UserMapper;
import com.yc.virtualgoodsapi.service.UserService;
import com.yc.virtualgoodsapi.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public String login(UserLoginDTO loginDTO) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginDTO.getUsername());
        User user = this.getOne(wrapper);

        if (user == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        return JwtUtils.generateToken(user.getUserId(), user.getUsername());
    }

    @Override
    public void recharge(Long userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0哦！");
        }
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在！");
        }
        user.setBalance(user.getBalance().add(amount));
        this.updateById(user);
    }
}
