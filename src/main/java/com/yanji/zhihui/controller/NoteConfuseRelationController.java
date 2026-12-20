// Author: jinshuyu_
package com.yanji.zhihui.controller;

import com.yanji.zhihui.common.Result;
import com.yanji.zhihui.entity.NoteConfuseRelation;
import com.yanji.zhihui.service.NoteConfuseRelationService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** 易混淆关联控制器 */
@RestController
@RequestMapping("/api/business/relation")
public class NoteConfuseRelationController {

    private final NoteConfuseRelationService service;

    public NoteConfuseRelationController(NoteConfuseRelationService service) {
        this.service = service;
    }

    @GetMapping("/list")
    public Result<List<NoteConfuseRelation>> list(@RequestParam Long noteId) {
        return Result.ok(service.findByNoteId(noteId));
    }

    /** 人工确认绑定 */
    @PostMapping("/bind")
    public Result<?> bind(@RequestParam Long noteIdA, @RequestParam Long noteIdB) {
        service.bind(noteIdA, noteIdB);
        return Result.ok("混淆关联已建立", null);
    }

    /** 解除绑定 */
    @PostMapping("/unbind")
    public Result<?> unbind(@RequestParam Long noteIdA, @RequestParam Long noteIdB) {
        service.unbind(noteIdA, noteIdB);
        return Result.ok("混淆关联已解除", null);
    }
}
