// Author: jinshuyu_
package com.yanji.zhihui.common;

import lombok.Data;

/**
 * 统一接口返回包装
 * 所有后端接口返回该结构，便于前端统一处理成功/失败反馈。
 */
@Data
public class Result<T> {
    /** 业务状态码：200 成功，其他为失败 */
    private int code;
    /** 提示信息（前端弹窗展示） */
    private String msg;
    /** 数据体 */
    private T data;

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMsg("操作成功");
        r.setData(data);
        return r;
    }

    public static <T> Result<T> ok(String msg, T data) {
        Result<T> r = ok(data);
        r.setMsg(msg);
        return r;
    }

    public static <T> Result<T> fail(String msg) {
        Result<T> r = new Result<>();
        r.setCode(500);
        r.setMsg(msg);
        return r;
    }

    /** 指定状态码的失败返回（如 400 参数错误），便于前端区分"参数问题"与"系统故障" */
    public static <T> Result<T> fail(int code, String msg) {
        Result<T> r = fail(msg);
        r.setCode(code);
        return r;
    }
}
