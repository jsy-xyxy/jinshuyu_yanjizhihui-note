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
    /** force=false 时仅回收站有笔记也会拦截；force=true 连回收站笔记一并彻底清除后删除科目 */
    void delete(Long id, boolean force);
}
