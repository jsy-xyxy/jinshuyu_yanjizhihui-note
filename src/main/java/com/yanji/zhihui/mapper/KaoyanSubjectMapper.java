// Author: jinshuyu_
package com.yanji.zhihui.mapper;

import com.yanji.zhihui.entity.KaoyanSubject;
import java.util.List;
import java.util.Map;

/**
 * 考研科目数据访问层
 */
public interface KaoyanSubjectMapper {

    int insert(KaoyanSubject subject);

    int updateById(KaoyanSubject subject);

    int deleteById(Long id);

    KaoyanSubject findById(Long id);

    List<KaoyanSubject> findAll();

    /** 统计该科目下笔记数量（删除前校验用） */
    int countNotesBySubjectId(Long subjectId);

    /** 含回收站软删笔记的计数：删除科目前的完整引用检查（物理删除须无任何外键引用） */
    int countAllNotesBySubjectId(Long subjectId);

    /** 按科目分组统计笔记数量（科目管理页展示用），返回 [{subjectId, cnt}] */
    List<Map<String, Object>> countNotesGroupBySubject();
}
