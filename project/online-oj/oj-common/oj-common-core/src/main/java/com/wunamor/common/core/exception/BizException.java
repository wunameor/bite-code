package com.wunamor.common.core.exception;

import com.wunamor.common.core.enums.ResultCodeEnum;
import lombok.Getter;

/**
 * 业务异常。
 *
 * <p>由 Service 层在业务规则不满足时抛出，携带业务状态码；
 * 由全局异常处理器统一转换为 {@code Result} 响应。
 */
@Getter
public class BizException extends RuntimeException {

    /**
     * 业务状态码，对应 {@link ResultCodeEnum#getCode()}
     */
    private final int code;

    /**
     * 使用预定义状态码创建异常。
     *
     * @param resultCodeEnum 状态码枚举，消息取自枚举
     */
    public BizException(ResultCodeEnum resultCodeEnum) {
        super(resultCodeEnum.getMsg());
        this.code = resultCodeEnum.getCode();
    }

    /**
     * 使用预定义状态码，但自定义提示消息。
     *
     * @param resultCodeEnum 状态码枚举，只取 code
     * @param msg            自定义提示消息
     */
    public BizException(ResultCodeEnum resultCodeEnum, String msg) {
        super(msg);
        this.code = resultCodeEnum.getCode();
    }

    /**
     * 完全自定义状态码和消息。
     *
     * @param code 业务状态码
     * @param msg  提示消息
     */
    public BizException(int code, String msg) {
        super(msg);
        this.code = code;
    }
}
