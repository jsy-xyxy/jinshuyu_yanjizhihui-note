// Author: jinshuyu_
package com.yanji.zhihui.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置：注册登录拦截器。
 * 放行：登录接口、静态页面、静态资源。
 * 拦截：所有 /api/business/** 业务接口。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/api/business/**")
                .excludePathPatterns("/login.html", "/api/auth/**", "/css/**", "/js/**", "/");
    }
}
