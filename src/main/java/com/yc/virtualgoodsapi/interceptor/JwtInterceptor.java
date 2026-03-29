package com.yc.virtualgoodsapi.interceptor;

import com.yc.virtualgoodsapi.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 登录拦截器 (核心：在请求到达 Controller 之前进行拦截)
 */
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 从 HTTP 请求头 (Header) 中获取名叫 "Authorization" 的令牌
        String token = request.getHeader("Authorization");

        // 2. OPTIONS 预检请求直接放行，不校验 Token
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 3. 检查前端有没有传 Token (前端规范一般会加上 "Bearer " 前缀，我们把它截取掉)
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7); // 去掉前7个字符 "Bearer "，拿到真正的加密字符串
        }
        // 4. 如果连 Token 都没有，直接打回
        if (!StringUtils.hasText(token)) {
            throw new RuntimeException("无权访问：请先登录！(缺少 Token)");
        }

        // 4. 调用咱们之前写的工具类，验证这个 Token 是不是伪造的，或者有没有过期
        Claims claims = JwtUtils.getClaimsByToken(token);
        if (claims == null) {
            throw new RuntimeException("无权访问：登录已过期或 Token 无效，请重新登录！");
        }

        // 5. 验证通过！还可以把当前登录用户的 ID 存进 request 里，方便后面的业务直接用
        request.setAttribute("currentUserId", claims.get("userId"));
        request.setAttribute("currentUsername", claims.get("username"));

        // 返回 true 代表放行，允许请求继续往下走，去访问对应的 Controller
        return true;
    }
}