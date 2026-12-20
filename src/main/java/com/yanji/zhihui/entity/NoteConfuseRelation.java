// Author: jinshuyu_
package com.yanji.zhihui.entity;

import lombok.Data;
import java.util.Date;

/**
 * 易混淆笔记关联实体 —— 对应 note_confuse_relation 表
 *
 * 一条记录表示两条笔记互相绑定，查询混淆列表时需同时匹配 noteIdA 与 noteIdB。
 */
@Data
public class NoteConfuseRelation {
    private Long id;
    /** 笔记A的ID */
    private Long noteIdA;
    /** 笔记B的ID */
    private Long noteIdB;
    /** 绑定时间 */
    private Date createTime;

    /* ===== 非表字段：联表查询展示用 ===== */
    /** 与本条笔记构成混淆关系的另一条笔记ID */
    private Long confusedNoteId;
    /** 另一条笔记的原文摘要 */
    private String confusedNoteText;
    /** 另一条笔记的核心考点 */
    private String confusedCorePoint;
}
