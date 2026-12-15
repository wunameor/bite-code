package com.wunamor.common.core.domain;

import com.wunamor.common.core.enums.ResultCodeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> {
    private int code;
    private String msg;
    private T data;

    public static <T> Result<T> ok(T data) {
        return createResult(data, ResultCodeEnum.SUCCESS);
    }

    public static <T> Result<T> ok() {
        return createResult(null, ResultCodeEnum.SUCCESS);
    }

    public static <T> Result<T> fail(ResultCodeEnum resultCodeEnum) {
        return createResult(null, resultCodeEnum);
    }

    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }

    public static <T> Result<T> fail() {
        return createResult(null, ResultCodeEnum.FAILED);
    }

    private static <T> Result<T> createResult(T data, ResultCodeEnum resultCodeEnum) {
        return new Result<>(
                resultCodeEnum.getCode(),
                resultCodeEnum.getMsg(),
                data
        );
    }
}
