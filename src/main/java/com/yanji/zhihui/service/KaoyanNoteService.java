// Author: jinshuyu_
package com.yanji.zhihui.service;

import com.yanji.zhihui.entity.KaoyanNote;
import java.util.List;
import java.util.Map;

/** 考研笔记业务层 */
public interface KaoyanNoteService {

    List<KaoyanNote> findByCondition(Map<String, Object> params);

    KaoyanNote findById(Long id);

    void add(KaoyanNote note);

    void update(KaoyanNote note);

    /** 人工编辑：更新笔记全部可编辑字段（含 AI 字段，用于修正幻觉） */
    void updateAll(KaoyanNote note);

    void delete(Long id);

    /** 回收站：已删除（软删除）笔记列表 */
    List<KaoyanNote> trashList();

    /** 从回收站恢复笔记 */
    void restore(Long id);

    /** 彻底删除（不可恢复） */
    void purge(Long id);

    /** 保存用户批注（理解/口诀/记忆技巧） */
    void saveAnnotation(Long noteId, String annotation);

    /** AI 生成自测题（题目+答案+解析），结果落库 */
    void generateQuiz(Long noteId);

    /** AI 将零散摘抄整理成分点背诵提纲，结果落库 */
    void generateOutline(Long noteId);

    List<KaoyanNote> searchForConfuse(String keyword, Long excludeId);

    /* ===== AI 智能能力：针对当前单条笔记调用，不做全库批量 ===== */

    /** 按钮1：智能解析考点、预判题型、复习优先级 */
    void analyzeNote(Long noteId);

    /** 按钮2：生成易错&出题陷阱提醒 */
    void generateMistakeTip(Long noteId);

    /** 按钮3：获取潜在混淆知识点方向提示（仅文字，不自动绑定） */
    void generateConfuseHint(Long noteId);

    /* ===== 创新点：复习闭环 + 幻觉治理 ===== */

    /** 今日待复习列表：由 AI 优先级驱动排期，到期笔记 */
    List<KaoyanNote> findDueNotes();

    /** 复习反馈：记录掌握度并推算下次复习时间 */
    void markReviewed(Long noteId, String masteryStatus);

    /** 预测未来若干次复习的日期与间隔（排期可视化，本地计算不写库） */
    List<Map<String, Object>> previewReviewPlan(Long noteId, int steps);

    /** 计算校正标记：current 与 orig 不一致则视为人工改过，供详情页展示对照 */
    void fillCorrectionFlags(KaoyanNote note);

    /** 拍照/粘贴图片 OCR：调用视觉模型识别文字，返回纯文本（不写库） */
    String ocrExtract(String imageDataUrl);

    /** 星标切换：重点题收藏/取消 */
    void toggleStar(Long id, boolean starred);

    /** 学习统计总览：总览卡片 + 科目分布 + 掌握度分布 + 近14天录入 + 未来14天复习压力（内存聚合） */
    Map<String, Object> statsOverview();

    /**
     * 外部知识点批量导入（纯本地写库，不调用 AI）：
     * 逐条校验并入库，可选按原文去重，导入后按优先级自动安排首次复习时间。
     * 返回 {imported, skipped, failed:[{index, msg, snippet}]}
     */
    Map<String, Object> importNotes(List<KaoyanNote> notes, boolean skipDuplicate);
}
