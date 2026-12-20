// Author: jinshuyu_
package com.yanji.zhihui.service;

import com.yanji.zhihui.entity.NoteTag;
import java.util.List;

/** 复习标签业务层 */
public interface NoteTagService {
    List<NoteTag> listAll();
    void add(NoteTag tag);
    void update(NoteTag tag);
    void delete(Long id);
}
