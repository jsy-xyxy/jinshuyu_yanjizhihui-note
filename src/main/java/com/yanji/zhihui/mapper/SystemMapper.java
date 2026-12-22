// Author: jinshuyu_
package com.yanji.zhihui.mapper;

import com.yanji.zhihui.entity.Admin;
import com.yanji.zhihui.entity.KaoyanNote;
import com.yanji.zhihui.entity.KaoyanSubject;
import com.yanji.zhihui.entity.NoteConfuseRelation;
import com.yanji.zhihui.entity.NoteTag;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统级数据访问：仅供「备份导出 / 恢复导入」使用。
 * 与业务 Mapper 分离，避免改动既有查询（业务查询仍统一过滤 deleted=0）。
 */
public interface SystemMapper {

    /* ---------- 全量导出（含回收站软删笔记，备份必须完整） ---------- */
    List<Admin> listAllAdmins();
    List<KaoyanSubject> listAllSubjects();
    List<NoteTag> listAllTags();
    List<KaoyanNote> listAllNotes();
    List<NoteConfuseRelation> listAllRelations();

    /* ---------- 恢复：按外键顺序清空 ---------- */
    int clearRelations();
    int clearNotes();
    int clearSubjects();
    int clearTags();
    int clearAdmins();

    /* ---------- 恢复：保留原主键与原始时间 ---------- */
    int insertAdmin(Admin a);
    int insertSubject(KaoyanSubject s);
    int insertTag(NoteTag t);
    int insertNote(KaoyanNote n);
    int insertRelation(NoteConfuseRelation r);

    /** 统计当前库内记录数，用于恢复前确认 */
    int countNotes();
}
