// Author: jinshuyu_
package com.yanji.zhihui.mapper;

import com.yanji.zhihui.entity.NoteConfuseRelation;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 易混淆笔记关联数据访问层
 */
public interface NoteConfuseRelationMapper {

    /** 新增绑定（业务层保证 noteIdA < noteIdB 以避免重复） */
    int insert(NoteConfuseRelation relation);

    /** 解除绑定：删除该笔记相关的关系（A 或 B 命中） */
    int deleteByNoteIds(@Param("noteIdA") Long noteIdA, @Param("noteIdB") Long noteIdB);

    /** 查询是否已存在绑定（双向） */
    int countRelation(@Param("noteIdA") Long noteIdA, @Param("noteIdB") Long noteIdB);

    /** 查询某条笔记的全部混淆关联（联表带出另一条笔记摘要） */
    List<NoteConfuseRelation> findByNoteId(@Param("noteId") Long noteId);
}
