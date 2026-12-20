// Author: jinshuyu_
package com.yanji.zhihui.entity;

import lombok.Data;
import java.util.Date;

/**
 * 考研科目实体 —— 对应 kaoyan_subject 表
 */
@Data
public class KaoyanSubject {
    private Long id;
    /** 科目名称 */
    private String subjectName;
    /** 科目描述 */
    private String description;
    /** 排序号 */
    private Integer sortNo;
    private Date createTime;
    private Date updateTime;
}
