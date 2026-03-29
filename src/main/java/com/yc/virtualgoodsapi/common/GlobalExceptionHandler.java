package com.yc.virtualgoodsapi.common;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理所有未被更具体 Handler 捕获的异常（兜底，返回 500）
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e, HttpServletResponse response) {
        log.error("系统发生未知异常: ", e);
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        return Result.error(500, "服务器开小差了：" + e.getMessage());
    }

    /**
     * 处理参数校验异常（返回 400）
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<String> handleIllegalArgumentException(IllegalArgumentException e, HttpServletResponse response) {
        log.warn("参数非法: {}", e.getMessage());
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        return Result.error(400, e.getMessage());
    }

    /**
     * 处理 JwtInterceptor 抛出的未授权 RuntimeException（返回 401）
     * 这样前端的响应拦截器 status===401 判断才能触发，自动跳转到登录页
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e, HttpServletResponse response) {
        String msg = e.getMessage();
        if (msg != null && (msg.contains("无权访问") || msg.contains("Token") || msg.contains("登录"))) {
            log.warn("鉴权失败: {}", msg);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return Result.error(401, msg);
        }
        log.error("业务运行时异常: ", e);
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        return Result.error(500, msg);
    }
}
