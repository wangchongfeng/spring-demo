package com.example.demo.common;

public class Result<T> {
    private int status;
    private String msg;
    private T data;

    private Result(int status, String msg, T data) {
        this.status = status;
        this.msg = msg;
        this.data = data;
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "", data);
    }

    public static <T> Result<T> ok(int status, T data) {
        return new Result<>(status, "", data);
    }

    public static <T> Result<T> fail(int status, String msg) {
        return new Result<>(status, msg, null);
    }

    public int getStatus() { return status; }
    public String getMsg() { return msg; }
    public T getData() { return data; }
}
