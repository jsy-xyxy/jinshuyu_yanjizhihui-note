// Author: jinshuyu_
package com.yanji.zhihui.config;

import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 简单登录拦截：未登录访问业务接口跳转/返回未登录提示。
 * 前端为静态页面 + Ajax，这里对未登录的 Ajax 请求返回 JSON，页面层再跳登录页。
 */
public class LoginInterceptor implements HandlerInterceptor {

    public static final String SESSION_ADMIN = "loginAdmin";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws IOException {
        Object admin = request.getSession().getAttribute(SESSION_ADMIN);
        if (admin == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录，请先登录\"}");
            return false;
        }
        return true;
    }
}
