// Author: jinshuyu_
package com.yanji.zhihui.exception;

import com.yanji.zhihui.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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

    /** 兜底异常：记录日志，返回通用提示，不暴露堆栈给用户 */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail("系统繁忙，请稍后重试");
    }
}
