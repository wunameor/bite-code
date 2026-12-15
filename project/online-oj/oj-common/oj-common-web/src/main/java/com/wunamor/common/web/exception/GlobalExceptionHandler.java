package com.wunamor.common.web.exception;

import com.wunamor.common.core.domain.Result;
import com.wunamor.common.core.enums.ResultCodeEnum;
import com.wunamor.common.core.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器。
 *
 * <p>把 Controller / Service 抛出的各类异常统一转换为 {@link Result}，
 * 避免在每个接口里写 try-catch。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常：使用异常自带的状态码和消息。
     *
     * @param e       业务异常
     * @param request 当前请求，用于记录日志
     * @return 统一失败响应
     */
    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException e, HttpServletRequest request) {
        log.warn("业务异常, uri={}, code={}, msg={}", request.getRequestURI(), e.getCode(), e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * @RequestBody 参数校验失败（配合 @Valid 使用）。
     *
     * @param e       校验异常
     * @param request 当前请求
     * @return 统一失败响应，消息取第一个字段错误
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
                                                     HttpServletRequest request) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String msg = fieldError == null
                ? ResultCodeEnum.FAILED_PARAMS_VALIDATE.getMsg()
                : fieldError.getDefaultMessage();
        log.warn("参数校验失败, uri={}, msg={}", request.getRequestURI(), msg);
        return Result.fail(ResultCodeEnum.FAILED_PARAMS_VALIDATE.getCode(), msg);
    }

    /**
     * 表单/查询参数绑定校验失败。
     *
     * @param e       绑定异常
     * @param request 当前请求
     * @return 统一失败响应
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e, HttpServletRequest request) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String msg = fieldError == null
                ? ResultCodeEnum.FAILED_PARAMS_VALIDATE.getMsg()
                : fieldError.getDefaultMessage();
        log.warn("参数绑定失败, uri={}, msg={}", request.getRequestURI(), msg);
        return Result.fail(ResultCodeEnum.FAILED_PARAMS_VALIDATE.getCode(), msg);
    }

    /**
     * 缺少必填请求参数。
     *
     * @param e       缺参异常
     * @param request 当前请求
     * @return 统一失败响应
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleMissingParameter(MissingServletRequestParameterException e,
                                               HttpServletRequest request) {
        String msg = "缺少必要参数：" + e.getParameterName();
        log.warn("缺少请求参数, uri={}, msg={}", request.getRequestURI(), msg);
        return Result.fail(ResultCodeEnum.FAILED_PARAMS_VALIDATE.getCode(), msg);
    }

    /**
     * 请求体无法解析，例如 JSON 格式错误。
     *
     * @param e       解析异常
     * @param request 当前请求
     * @return 统一失败响应
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleMessageNotReadable(HttpMessageNotReadableException e,
                                                 HttpServletRequest request) {
        log.warn("请求体解析失败, uri={}", request.getRequestURI());
        return Result.fail(ResultCodeEnum.FAILED_PARAMS_VALIDATE);
    }

    /**
     * 请求方法不支持，例如对只允许 GET 的接口发起 POST。
     *
     * @param e       方法不支持异常
     * @param request 当前请求
     * @return 统一失败响应
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<Void> handleMethodNotSupported(HttpRequestMethodNotSupportedException e,
                                                 HttpServletRequest request) {
        log.warn("请求方法不支持, uri={}, method={}", request.getRequestURI(), e.getMethod());
        return Result.fail(ResultCodeEnum.FAILED);
    }

    /**
     * 静态资源或接口路径不存在。
     *
     * @param e       资源不存在异常
     * @param request 当前请求
     * @return 统一失败响应
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Result<Void> handleNoResourceFound(NoResourceFoundException e, HttpServletRequest request) {
        log.warn("资源不存在, uri={}", request.getRequestURI());
        return Result.fail(ResultCodeEnum.FAILED_NOT_EXISTS);
    }

    /**
     * 兜底异常：未预料到的错误，记录完整堆栈，对外只返回友好提示。
     *
     * @param e       任意异常
     * @param request 当前请求
     * @return 统一失败响应
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常, uri={}", request.getRequestURI(), e);
        return Result.fail(ResultCodeEnum.ERROR);
    }
}
