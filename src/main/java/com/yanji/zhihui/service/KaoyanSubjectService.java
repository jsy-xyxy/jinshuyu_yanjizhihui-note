// Author: jinshuyu_
package com.yanji.zhihui.service;

import com.yanji.zhihui.entity.KaoyanSubject;
import java.util.List;

/** 考研科目业务层 */
public interface KaoyanSubjectService {
    List<KaoyanSubject> listAll();
    KaoyanSubject findById(Long id);
    void add(KaoyanSubject subject);
    void update(KaoyanSubject subject);
    void delete(Long id);
}
