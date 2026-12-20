// Author: jinshuyu_
package com.yanji.zhihui.service.impl;

import com.yanji.zhihui.entity.KaoyanSubject;
import com.yanji.zhihui.mapper.KaoyanNoteMapper;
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
    private final KaoyanNoteMapper noteMapper;

    public KaoyanSubjectServiceImpl(KaoyanSubjectMapper mapper, KaoyanNoteMapper noteMapper) {
        this.mapper = mapper;
        this.noteMapper = noteMapper;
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
    public void delete(Long id, boolean force) {
        // 业务约束：仍有活跃笔记时不允许删除，避免脏数据
        int active = mapper.countNotesBySubjectId(id);
        if (active > 0) {
            throw new IllegalStateException("该科目下仍有 " + active + " 条笔记，请先删除这些笔记，或在编辑笔记时改挂到其他科目");
        }
        // 只剩回收站中的软删笔记时默认也拦截（防止误删不可恢复）；force=true 表示用户已确认连回收站一起清除
        int trashed = mapper.countAllNotesBySubjectId(id);
        if (trashed > 0 && !force) {
            throw new IllegalStateException("该科目在回收站中还有 " + trashed + " 条笔记，可先清空回收站后再删除科目");
        }
        if (trashed > 0) {
            noteMapper.purgeBySubjectId(id); // 先物理清除回收站笔记，再删科目，避免外键冲突
        }
        mapper.deleteById(id);
    }
}
