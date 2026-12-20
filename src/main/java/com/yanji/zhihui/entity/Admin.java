// Author: jinshuyu_
package com.yanji.zhihui.entity;

import lombok.Data;
import java.util.Date;

/**
 * 管理员实体 —— 对应 admin 表
 */
@Data
public class Admin {
    private Long id;
    /** 登录账号 */
    private String username;
    /** 登录密码 */
    private String password;
    /** 姓名 */
    private String realName;
    /** 创建时间 */
    private Date createTime;
}
