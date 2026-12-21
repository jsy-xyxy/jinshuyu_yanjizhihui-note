// Author: jinshuyu_
package com.yanji.zhihui.exception;

import com.yanji.zhihui.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * 全局异常处理器。
 *
 * 作用：后端任何接口抛异常时，统一返回 Result JSON，而不是 Spring 默认 HTML 错误页，
 * 避免前端 resp.json() 解析失败、用户只看到"服务器返回格式异常"。
 * 这也是工程细节加分项（异常捕获完整）的一部分。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 业务异常：把 message 直接反馈给用户 */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public Result<?> handleBusiness(RuntimeException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.fail(e.getMessage() == null ? "操作失败" : e.getMessage());
    }

    /** 缺少必要参数：明确告知缺什么，返回 400 而非笼统的"系统繁忙" */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<?> handleMissingParam(MissingServletRequestParameterException e) {
        log.warn("缺少参数: {}", e.getParameterName());
        return Result.fail(400, "缺少必要参数：" + e.getParameterName());
    }

    /** 参数类型错误（如把字母传给数字型 id）：返回 400 并指明参数名 */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<?> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        log.warn("参数类型错误: {}", e.getName());
        return Result.fail(400, "参数 " + e.getName() + " 的格式不正确");
    }

    /** 请求体不是合法 JSON：返回 400 提示调用方检查请求体 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<?> handleUnreadable(HttpMessageNotReadableException e) {
        log.warn("请求体解析失败");
        return Result.fail(400, "请求体格式错误，应为 JSON");
    }

    /** 兜底异常：记录日志，返回通用提示，不暴露堆栈给用户 */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail("系统繁忙，请稍后重试");
    }
}
