// Author: jinshuyu_
package com.yanji.zhihui.entity;

import lombok.Data;
import java.util.Date;

/**
 * 考研笔记核心实体，对应 kaoyan_note 表。
 * 设计要点：tagIds 逗号分隔存储，避免第 6 张中间表；AI 字段全部落库且可人工编辑修正幻觉。
 */
@Data
public class KaoyanNote {
    private Long id;
    private Long subjectId;
    /** 标签ID列表，逗号分隔，如 1,3 */
    private String tagIds;
    private String originalText;
    private String sourceInfo;

    /* ===== AI 生成字段（可人工编辑） ===== */
    private String aiCorePoint;
    /** 题型：选择题/简答题/论述题 */
    private String aiExamType;
    /** 优先级：必背/熟悉/了解 */
    private String aiReviewLevel;
    private String aiMistakeTip;
    /** 混淆方向提示（仅文字，人工确认绑定） */
    private String aiConfuseHint;

    /* ===== 批注 / AI 整理扩展 ===== */
    /** 用户批注：自己的理解、口诀、记忆技巧 */
    private String userAnnotation;
    /** AI 生成的自测题（题目+答案+解析） */
    private String aiQuiz;
    /** AI 整理的背诵提纲（结构化重排） */
    private String aiOutline;

    /* ===== 幻觉治理：AI 原始输出快照（人工修改 current 时保留） ===== */
    private String aiCorePointOrig;
    private String aiExamTypeOrig;
    private String aiReviewLevelOrig;
    private String aiMistakeTipOrig;

    /* ===== 复习闭环：掌握度 + 排期 ===== */
    /** 掌握度：未掌握/巩固中/已掌握 */
    private String masteryStatus;
    private Date lastReviewTime;
    /** 由 AI 优先级与掌握度推算 */
    private Date nextReviewTime;
    private Integer reviewCount;
    /** 星标收藏：1=重点题 */
    private Integer starred;
    /** 回收站标记：1=已删除待恢复 */
    private Integer deleted;

    /* ===== 派生字段：是否人工校正过，仅前端展示，非表字段 ===== */
    private Boolean coreCorrected;
    private Boolean levelCorrected;
    private Boolean typeCorrected;
    private Boolean mistakeCorrected;

    private Date createTime;
    private Date updateTime;

    /* ===== 非表字段：联表查询展示用 ===== */
    private String subjectName;
    private String tagNames;
}
