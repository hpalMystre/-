package com.yc.virtualgoodsapi.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yc.virtualgoodsapi.common.Result;
import com.yc.virtualgoodsapi.dto.UserLoginDTO;
import com.yc.virtualgoodsapi.entity.User;
import com.yc.virtualgoodsapi.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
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

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Operation(summary = "用户注册", description = "传入账号密码，默认注册为买家(role=2)")
    @PostMapping("/register")
    public Result<String> register(@RequestBody UserLoginDTO registerDTO) {
        if (registerDTO.getUsername() == null || registerDTO.getUsername().trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        if (registerDTO.getPassword() == null || registerDTO.getPassword().trim().isEmpty()) {
            return Result.error(400, "密码不能为空");
        }
        // 检查用户名是否已存在
        QueryWrapper<User> check = new QueryWrapper<>();
        check.eq("username", registerDTO.getUsername());
        if (userService.getOne(check) != null) {
            return Result.error(400, "用户名已存在，请换一个");
        }
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setBalance(BigDecimal.ZERO);
        user.setRole(2); // 默认买家
        userService.save(user);
        return Result.success("注册成功！欢迎加入 V-SHOP");
    }

    @Operation(summary = "用户登录", description = "传入账号密码，成功后返回 JWT Token 令牌及角色权限信息")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody UserLoginDTO loginDTO) {
        String token = userService.login(loginDTO);

        if (token == null || token.isEmpty()) {
            return Result.error("用户名或密码错误");
        }

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginDTO.getUsername());
        User user = userService.getOne(queryWrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("role", user.getRole());
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());

        return Result.success(data);
    }

    @Operation(summary = "获取当前登录用户信息", description = "必须携带Token")
    @GetMapping("/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        Long userId = ((Number) request.getAttribute("currentUserId")).longValue();
        User user = userService.getById(userId);
        user.setPassword(null);
        return Result.success(user);
    }

    @Operation(summary = "账户模拟充值", description = "给自己加钱！传入充值金额即可")
    @PostMapping("/recharge")
    public Result<String> recharge(@RequestParam BigDecimal amount, HttpServletRequest request) {
        Long userId = ((Number) request.getAttribute("currentUserId")).longValue();
        userService.recharge(userId, amount);
        return Result.success("充值成功！快去买买买吧~");
    }

    @Operation(summary = "修改密码", description = "会将新密码加密后存入数据库")
    @PostMapping("/updatePassword")
    public Result<String> updatePassword(@RequestParam String newPassword, HttpServletRequest request) {
        Long userId = ((Number) request.getAttribute("currentUserId")).longValue();
        User user = userService.getById(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        userService.updateById(user);
        return Result.success("密码修改成功！");
    }
}
