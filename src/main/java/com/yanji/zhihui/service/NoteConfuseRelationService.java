// Author: jinshuyu_
package com.yanji.zhihui.service;

import com.yanji.zhihui.entity.NoteConfuseRelation;
import java.util.List;

/** 易混淆关联业务层 */
public interface NoteConfuseRelationService {

    /** 人工确认绑定两条笔记（业务层保证规范化，防重复） */
    void bind(Long noteIdA, Long noteIdB);

    /** 解除绑定 */
    void unbind(Long noteIdA, Long noteIdB);

    /** 查询某笔记的混淆关联列表 */
    List<NoteConfuseRelation> findByNoteId(Long noteId);
}
