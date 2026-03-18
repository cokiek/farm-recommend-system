package org.example.farmrecommendsystem.common;

import lombok.Data;

// 统一返回结果
@Data
public class Result<T> {
    private Integer code; // 状态码：200成功，500失败，404未找到，400参数错误
    private String msg; // 提示信息
    private T data; // 返回数据

    public Result(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // 静态构造方法（简化调用）
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(200, msg, data);
    }

    public static <T> Result<T> error(Integer code, String msg) {
        return new Result<>(code, msg, null);
    }

    public static <T> Result<T> error(String msg) {
        return new Result<>(500, msg, null);
    }
}