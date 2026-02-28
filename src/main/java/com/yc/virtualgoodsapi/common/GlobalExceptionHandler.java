package com.yc.virtualgoodsapi.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 原生 Java 的写法：取代 @Slf4j，手动创建一个属于这个类的日志打印器
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        // 现在这里的 log 绝对不会报错找不到符号了
        log.error("系统发生未知异常: ", e);
        return Result.error(500, "服务器开小差了：" + e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<String> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("参数非法: {}", e.getMessage());
        return Result.error(400, e.getMessage());
    }
}