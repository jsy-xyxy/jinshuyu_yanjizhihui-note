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

    List<KaoyanNote> searchForConfuse(String keyword, Long excludeId);

    /* ===== AI 智能能力：针对当前单条笔记调用，不做全库批量 ===== */

    /** 按钮1：智能解析考点、预判题型、复习优先级 */
    void analyzeNote(Long noteId);

    /** 按钮2：生成易错&出题陷阱提醒 */
    void generateMistakeTip(Long noteId);

    /** 按钮3：获取潜在混淆知识点方向提示（仅文字，不自动绑定） */
    void generateConfuseHint(Long noteId);
}
