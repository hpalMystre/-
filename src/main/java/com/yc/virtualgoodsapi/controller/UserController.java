package com.yc.virtualgoodsapi.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yc.virtualgoodsapi.common.Result;
import com.yc.virtualgoodsapi.dto.UserLoginDTO;
import com.yc.virtualgoodsapi.entity.User;
import com.yc.virtualgoodsapi.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Tag(name = "用户管理模块", description = "提供用户注册、登录等接口")
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "用户登录", description = "传入账号密码，成功后返回 JWT Token 令牌及角色权限信息")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody UserLoginDTO loginDTO) {
        // 1. 调用原有的登录逻辑获取 token (如果密码错误，这里应该会抛出异常或返回null)
        String token = userService.login(loginDTO);

        if (token == null || token.isEmpty()) {
            return Result.error("用户名或密码错误");
        }

        // 2. 🔥 核心升级：查出当前登录用户的完整信息，提取角色和ID
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginDTO.getUsername());
        User user = userService.getOne(queryWrapper);

        // 3. 把 Token 和 身份信息 打包在一个 Map 里返回给前端
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("role", user.getRole());       // 务必确保你的 User 实体类里已经加上了 private Integer role; 字段
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());

        return Result.success(data);
    }

    @Operation(summary = "获取当前登录用户信息", description = "测试拦截器是否生效 (必须带Token)")
    @GetMapping("/info")
    public Result<User> getUserInfo(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = ((Number) request.getAttribute("currentUserId")).longValue();
        User user = userService.getById(userId);
        user.setPassword(null); // 抹除密码密文
        return Result.success(user);
    }

    @Operation(summary = "账户模拟充值", description = "给自己加钱！传入充值金额即可")
    @PostMapping("/recharge")
    public Result<String> recharge(@RequestParam BigDecimal amount, jakarta.servlet.http.HttpServletRequest request) {
        Long userId = ((Number) request.getAttribute("currentUserId")).longValue();
        userService.recharge(userId, amount);
        return Result.success("充值成功！快去买买买吧~");
    }

    @Operation(summary = "修改密码", description = "会将新密码加密后存入数据库")
    @PostMapping("/updatePassword")
    public Result<String> updatePassword(@RequestParam String newPassword, jakarta.servlet.http.HttpServletRequest request) {
        Long userId = ((Number) request.getAttribute("currentUserId")).longValue();
        User user = userService.getById(userId);

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String encodedPassword = encoder.encode(newPassword);

        user.setPassword(encodedPassword);
        userService.updateById(user);

        return Result.success("密码修改成功，数据库里现在是安全的密文啦！");
    }
}