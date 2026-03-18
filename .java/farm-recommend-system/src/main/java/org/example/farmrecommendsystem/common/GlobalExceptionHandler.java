package org.example.farmrecommendsystem.common;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

// 全局异常处理
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 处理参数校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleValidException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldError().getDefaultMessage();
        return Result.error(400, msg);
    }

    // 处理404异常
    @ExceptionHandler(NoHandlerFoundException.class)
    public Result<String> handle404Exception(NoHandlerFoundException e) {
        return Result.error(404, "接口不存在");
    }

    // 处理所有其他异常
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        e.printStackTrace(); // 打印异常日志，方便调试
        return Result.error(500, "服务器内部错误：" + e.getMessage());
    }
}