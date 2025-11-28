package org.tested.common;

import lombok.Data;

/**
 * 统一响应体（性能测试简化版）
 */
@Data
public class Result<T> {
    private int code; // 200成功，500失败，400参数错误
    private String msg;
    private T data;

    // 静态工具方法
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> fail(String msg) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }

    public static <T> Result<T> paramError(String msg) {
        Result<T> result = new Result<>();
        result.setCode(400);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }
}