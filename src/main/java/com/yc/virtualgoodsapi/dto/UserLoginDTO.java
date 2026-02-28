package com.yc.virtualgoodsapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "用户登录参数接收类")
public class UserLoginDTO {

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "密码", example = "123456")
    private String password;

    // 手动加上 Getter 和 Setter

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}