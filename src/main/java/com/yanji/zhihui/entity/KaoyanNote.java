package com.yanji.zhihui.entity;

import lombok.Data;
import java.util.Date;

/**
 * 考研笔记核心实体 —— 对应 kaoyan_note 表
 *
 * 设计要点：
 * 1. tagIds 用逗号分隔存储标签ID，避免引入第 6 张中间表，严格遵守「共 5 张表」约束；
 * 2. aiCorePoint/aiExamType/aiReviewLevel/aiMistakeTip/aiConfuseHint 为 AI 生成字段，
 *    全部落库，并允许人工编辑修改以修正大模型幻觉；
 * 3. subjectName / tagNames 是非表字段，仅用于联表查询后前端展示。
 */
@Data
public class KaoyanNote {
    private Long id;
    /** 所属科目ID */
    private Long subjectId;
    /** 标签ID列表，逗号分隔，如 1,3 */
    private String tagIds;
    /** 摘抄原文 */
    private String originalText;
    /** 资料来源 */
    private String sourceInfo;

    /* ===== AI 生成字段（可人工编辑） ===== */
    /** AI 核心考点 */
    private String aiCorePoint;
    /** AI 预判题型：选择题/简答题/论述题 */
    private String aiExamType;
    /** AI 复习优先级：必背/熟悉/了解 */
    private String aiReviewLevel;
    /** AI 易错&出题陷阱提醒 */
    private String aiMistakeTip;
    /** AI 潜在混淆知识点方向提示（仅文字，不自动绑定） */
    private String aiConfuseHint;

    private Date createTime;
    private Date updateTime;

    /* ===== 非表字段：联表查询展示用 ===== */
    /** 科目名称（JOIN kaoyan_subject 得到） */
    private String subjectName;
    /** 标签名称（JOIN note_tag 后拼接，如 高频考点,易混淆） */
    private String tagNames;
}
