// Author: jinshuyu_
package com.yanji.zhihui.mapper;

import com.yanji.zhihui.entity.NoteTag;
import java.util.List;

/**
 * 复习标签数据访问层
 */
public interface NoteTagMapper {

    int insert(NoteTag tag);

    int updateById(NoteTag tag);

    int deleteById(Long id);

    NoteTag findById(Long id);

    List<NoteTag> findAll();

    /** 统计引用该标签的笔记数量（删除前校验，用 FIND_IN_SET 匹配逗号分隔的 tag_ids） */
    int countNotesUsingTag(Long id);
}
