// Author: jinshuyu_
package com.yanji.zhihui.entity;

import lombok.Data;
import java.util.Date;

/**
 * 复习标签实体 —— 对应 note_tag 表
 */
@Data
public class NoteTag {
    private Long id;
    /** 标签名称：高频考点/错题/易混淆/背诵重点/了解即可 */
    private String tagName;
    /** 展示色值 */
    private String tagColor;
    private Date createTime;
}
