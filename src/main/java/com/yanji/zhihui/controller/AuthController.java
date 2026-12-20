// Author: jinshuyu_
package com.yanji.zhihui.controller;

import com.yanji.zhihui.common.Result;
import com.yanji.zhihui.entity.Admin;
import com.yanji.zhihui.mapper.AdminMapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

/** 登录/退出控制器（公开接口，不被登录拦截） */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AdminMapper adminMapper;

    public AuthController(AdminMapper adminMapper) {
        this.adminMapper = adminMapper;
    }

    /** 登录校验：账号密码错误给出提示 */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> body, HttpSession session) {
        String username = body.get("username");
        String password = body.get("password");
        Admin admin = adminMapper.findByUsernameAndPassword(username, password);
        if (admin == null) {
            return Result.fail("账号或密码错误");
        }
        session.setAttribute("loginAdmin", admin);
        Map<String, Object> data = new HashMap<>();
        data.put("realName", admin.getRealName());
        return Result.ok("登录成功", data);
    }

    /** 退出登录 */
    @PostMapping("/logout")
    public Result<?> logout(HttpSession session) {
        session.invalidate();
        return Result.ok("已退出登录", null);
    }
}
