// Author: jinshuyu_
package com.yanji.zhihui.service.impl;

import com.yanji.zhihui.entity.NoteTag;
import com.yanji.zhihui.mapper.NoteTagMapper;
import com.yanji.zhihui.service.NoteTagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** 复习标签业务实现 */
@Service
public class NoteTagServiceImpl implements NoteTagService {

    private final NoteTagMapper mapper;

    public NoteTagServiceImpl(NoteTagMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public List<NoteTag> listAll() {
        return mapper.findAll();
    }

    @Override
    @Transactional
    public void add(NoteTag tag) {
        mapper.insert(tag);
    }

    @Override
    @Transactional
    public void update(NoteTag tag) {
        mapper.updateById(tag);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // 业务约束：标签仍被笔记引用时不允许删除，避免 tag_ids 残留无效ID
        if (mapper.countNotesUsingTag(id) > 0) {
            throw new IllegalStateException("该标签仍被笔记使用，请先移除笔记上的该标签再删除");
        }
        mapper.deleteById(id);
    }
}
