// Author: jinshuyu_
package com.yanji.zhihui.mapper;

import com.yanji.zhihui.entity.KaoyanNote;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 考研笔记数据访问层
 */
public interface KaoyanNoteMapper {

    int insert(KaoyanNote note);

    int updateById(KaoyanNote note);

    /** 局部更新：用于人工编辑只回写 current 字段，保留 orig 快照 */
    int updateAiFields(KaoyanNote note);

    /** AI 生成回填：current 与 orig 快照同时写成本次生成值 */
    int updateAiGenerated(KaoyanNote note);

    int deleteById(Long id);

    /** 按科目物理删除全部笔记（含回收站中的）：供删除科目前清理外键引用 */
    int purgeBySubjectId(@Param("subjectId") Long subjectId);

    KaoyanNote findById(Long id);

    /**
     * 多条件筛选查询：按科目、标签、关键词过滤。
     * @param params 含 subjectId / tagId / keyword 的查询参数
     */
    List<KaoyanNote> findByCondition(@Param("p") Map<String, Object> params);

    /** 按标签ID检索笔记（用于混淆关系绑定的候选搜索） */
    List<KaoyanNote> searchForConfuse(@Param("keyword") String keyword,
                                      @Param("excludeId") Long excludeId);

    /** 今日待复习：next_review_time 已到期或为空但已有优先级的笔记，按优先级+到期时间排序 */
    List<KaoyanNote> findDueNotes();

    /** 复习反馈：回写掌握度、上次复习时间、下次复习时间、复习次数+1 */
    int updateReview(KaoyanNote note);

    /** 初始化/重排复习计划：AI 解析出优先级后设置下次复习时间 */
    int updateReviewSchedule(KaoyanNote note);

    /** 星标切换：1=收藏重点题，0=取消 */
    int updateStarred(@Param("id") Long id, @Param("starred") Integer starred);

    /* ===== 批注 / AI 提纲 / AI 自测题 ===== */

    /** 局部更新批注与 AI 生成扩展字段（互不覆盖） */
    int updateExtras(KaoyanNote note);

    /* ===== 回收站 ===== */

    /** 回收站列表：已删除笔记 */
    List<KaoyanNote> findDeleted();

    /** 回收站操作：1=移入回收站（软删除），0=恢复 */
    int updateDeleted(@Param("id") Long id, @Param("deleted") Integer deleted);
}
