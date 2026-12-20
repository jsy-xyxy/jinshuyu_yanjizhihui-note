// Author: jinshuyu_
package com.yanji.zhihui.service.impl;

import com.yanji.zhihui.entity.NoteConfuseRelation;
import com.yanji.zhihui.mapper.KaoyanNoteMapper;
import com.yanji.zhihui.mapper.NoteConfuseRelationMapper;
import com.yanji.zhihui.service.NoteConfuseRelationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 易混淆关联业务实现
 * 关键：AI 只给文字提示，真正是否混淆由人工确认绑定，避免 AI 自动匹配产生大量错误数据。
 */
@Service
public class NoteConfuseRelationServiceImpl implements NoteConfuseRelationService {

    private final NoteConfuseRelationMapper mapper;
    private final KaoyanNoteMapper noteMapper;

    public NoteConfuseRelationServiceImpl(NoteConfuseRelationMapper mapper,
                                          KaoyanNoteMapper noteMapper) {
        this.mapper = mapper;
        this.noteMapper = noteMapper;
    }

    @Override
    @Transactional
    public void bind(Long noteIdA, Long noteIdB) {
        if (noteIdA.equals(noteIdB)) {
            throw new IllegalArgumentException("不能将笔记与自身绑定");
        }
        // 规范化顺序：小ID放A，避免 (A,B) 与 (B,A) 重复绑定
        long a = Math.min(noteIdA, noteIdB);
        long b = Math.max(noteIdA, noteIdB);
        if (noteMapper.findById(a) == null || noteMapper.findById(b) == null) {
            throw new IllegalArgumentException("笔记不存在，无法绑定");
        }
        if (mapper.countRelation(a, b) > 0) {
            throw new IllegalStateException("这两条笔记已经绑定过混淆关系");
        }
        NoteConfuseRelation relation = new NoteConfuseRelation();
        relation.setNoteIdA(a);
        relation.setNoteIdB(b);
        mapper.insert(relation);
    }

    @Override
    @Transactional
    public void unbind(Long noteIdA, Long noteIdB) {
        mapper.deleteByNoteIds(noteIdA, noteIdB);
    }

    @Override
    public List<NoteConfuseRelation> findByNoteId(Long noteId) {
        return mapper.findByNoteId(noteId);
    }
}
