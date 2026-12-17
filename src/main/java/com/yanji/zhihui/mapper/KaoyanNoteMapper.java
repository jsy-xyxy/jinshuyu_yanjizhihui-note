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

    /** 局部更新：用于 AI 按钮只回写 ai_* 字段，不覆盖人工修改 */
    int updateAiFields(KaoyanNote note);

    int deleteById(Long id);

    KaoyanNote findById(Long id);

    /**
     * 多条件筛选查询：按科目、标签、关键词过滤。
     * @param params 含 subjectId / tagId / keyword 的查询参数
     */
    List<KaoyanNote> findByCondition(@Param("p") Map<String, Object> params);

    /** 按标签ID检索笔记（用于混淆关系绑定的候选搜索） */
    List<KaoyanNote> searchForConfuse(@Param("keyword") String keyword,
                                      @Param("excludeId") Long excludeId);
}
