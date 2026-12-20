// Author: jinshuyu_
package com.yanji.zhihui.controller;

import com.yanji.zhihui.common.Result;
import com.yanji.zhihui.entity.NoteTag;
import com.yanji.zhihui.service.NoteTagService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 复习标签管理控制器 */
@RestController
@RequestMapping("/api/business/tag")
public class NoteTagController {

    private final NoteTagService service;

    public NoteTagController(NoteTagService service) {
        this.service = service;
    }

    @GetMapping("/list")
    public Result<List<NoteTag>> list() {
        return Result.ok(service.listAll());
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody NoteTag tag) {
        service.add(tag);
        return Result.ok("新增标签成功", null);
    }

    @PostMapping("/update")
    public Result<?> update(@RequestBody NoteTag tag) {
        service.update(tag);
        return Result.ok("修改标签成功", null);
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        service.delete(id);
        return Result.ok("删除标签成功", null);
    }
}
