// Author: jinshuyu_
package com.yanji.zhihui;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 研记智汇 —— 考研考点智能摘抄整理系统 启动类
 */
@SpringBootApplication
@MapperScan("com.yanji.zhihui.mapper")
public class YanjiZhihuiApplication {

    public static void main(String[] args) {
        SpringApplication.run(YanjiZhihuiApplication.class, args);
    }
}
