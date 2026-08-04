package com.campus.lostandfound.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    private boolean success;
    private String message;
    private T data;
    private int code;
    private long timestamp;

    public static <T> Result<T> success(T data) {
        return new Result<>(true, "操作成功", data, 200, System.currentTimeMillis());
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(true, message, data, 200, System.currentTimeMillis());
    }

    public static <T> Result<T> fail(String message) {
        return new Result<>(false, message, null, 500, System.currentTimeMillis());
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(false, message, null, code, System.currentTimeMillis());
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(false, message, null, code, System.currentTimeMillis());
    }
}
