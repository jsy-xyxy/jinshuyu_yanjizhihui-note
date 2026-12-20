// Author: jinshuyu_
package com.yanji.zhihui.service;

import com.yanji.zhihui.entity.KaoyanSubject;
import java.util.List;
import java.util.Map;

/** 考研科目业务层 */
public interface KaoyanSubjectService {
    List<KaoyanSubject> listAll();
    /** 按科目分组统计笔记数量 */
    List<Map<String, Object>> noteCountsGroupBySubject();
    KaoyanSubject findById(Long id);
    void add(KaoyanSubject subject);
    void update(KaoyanSubject subject);
    void delete(Long id);
}
