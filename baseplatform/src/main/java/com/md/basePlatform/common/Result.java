package com.md.basePlatform.common;

import java.util.List;

public class Result<T> {

    private int code;
    private String message;
    private T data;
    private PageInfo<T> pageInfo;

    public Result() {}

    public Result(int code, String message, T data, PageInfo<T> pageInfo) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.pageInfo = pageInfo;
    }

    // Getter and Setter methods
    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    public PageInfo<T> getPageInfo() { return pageInfo; }
    public void setPageInfo(PageInfo<T> pageInfo) { this.pageInfo = pageInfo; }

    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null, null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data, null);
    }

    public static <T> Result<T> success(T data, String message) {
        return new Result<>(200, message, data, null);
    }

    public static <T> Result<T> success(T data, PageInfo<T> pageInfo) {
        return new Result<>(200, "操作成功", data, pageInfo);
    }

    public static <T> Result<T> success(T data, PageInfo<T> pageInfo, String message) {
        return new Result<>(200, message, data, pageInfo);
    }

    public static <T> Result<List<T>> successList(List<T> data, PageInfo<?> pageInfo, String message) {
        Result<List<T>> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        // 由于类型不匹配，这里需要特殊处理
        result.setPageInfo((PageInfo<List<T>>) (PageInfo<?>) pageInfo);
        return result;
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null, null);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null, null);
    }

    public static <T> Result<T> badRequest(String message) {
        return new Result<>(400, message, null, null);
    }

    public static <T> Result<T> notFound(String message) {
        return new Result<>(404, message, null, null);
    }

    public static <T> Result<T> unauthorized(String message) {
        return new Result<>(401, message, null, null);
    }

    public static <T> Result<T> forbidden(String message) {
        return new Result<>(403, message, null, null);
    }
}