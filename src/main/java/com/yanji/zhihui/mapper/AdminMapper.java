// Author: jinshuyu_
package com.yanji.zhihui.mapper;

import com.yanji.zhihui.entity.Admin;
import org.apache.ibatis.annotations.Param;

/**
 * 管理员数据访问层
 */
public interface AdminMapper {

    /** 按账号密码查询（登录校验） */
    Admin findByUsernameAndPassword(@Param("username") String username,
                                    @Param("password") String password);

    /** 按账号查询 */
    Admin findByUsername(@Param("username") String username);
}
