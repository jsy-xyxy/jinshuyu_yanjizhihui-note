// Author: jinshuyu_
package com.yanji.zhihui.mapper;

import com.yanji.zhihui.entity.KaoyanSubject;
import java.util.List;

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
}
