// Author: jinshuyu_
package com.yanji.zhihui.service.impl;

import com.yanji.zhihui.entity.KaoyanSubject;
import com.yanji.zhihui.mapper.KaoyanSubjectMapper;
import com.yanji.zhihui.service.KaoyanSubjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

/** 考研科目业务实现 */
@Service
public class KaoyanSubjectServiceImpl implements KaoyanSubjectService {

    private final KaoyanSubjectMapper mapper;

    public KaoyanSubjectServiceImpl(KaoyanSubjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public List<KaoyanSubject> listAll() {
        return mapper.findAll();
    }

    @Override
    public List<Map<String, Object>> noteCountsGroupBySubject() {
        return mapper.countNotesGroupBySubject();
    }

    @Override
    public KaoyanSubject findById(Long id) {
        return mapper.findById(id);
    }

    @Override
    @Transactional
    public void add(KaoyanSubject subject) {
        mapper.insert(subject);
    }

    @Override
    @Transactional
    public void update(KaoyanSubject subject) {
        mapper.updateById(subject);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // 业务约束：科目下仍有笔记时不允许删除，避免脏数据。
        // 计数须包含回收站中的软删笔记（它们仍通过外键引用科目），否则物理删除会撞外键
        int cnt = mapper.countAllNotesBySubjectId(id);
        if (cnt > 0) {
            throw new IllegalStateException("该科目下仍有 " + cnt + " 条笔记（含回收站中的），请先彻底删除这些笔记，或在编辑笔记时改挂到其他科目");
        }
        mapper.deleteById(id);
    }
}
