// Author: jinshuyu_
package com.yanji.zhihui.controller;

import com.yanji.zhihui.common.Result;
import com.yanji.zhihui.entity.KaoyanSubject;
import com.yanji.zhihui.service.KaoyanSubjectService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** 考研科目管理控制器 */
@RestController
@RequestMapping("/api/business/subject")
public class KaoyanSubjectController {

    private final KaoyanSubjectService service;

    public KaoyanSubjectController(KaoyanSubjectService service) {
        this.service = service;
    }

    @GetMapping("/list")
    public Result<List<KaoyanSubject>> list() {
        return Result.ok(service.listAll());
    }

    /** 按科目分组统计笔记数量，供科目管理页展示 */
    @GetMapping("/noteCounts")
    public Result<List<Map<String, Object>>> noteCounts() {
        return Result.ok(service.noteCountsGroupBySubject());
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody KaoyanSubject subject) {
        service.add(subject);
        return Result.ok("新增科目成功", null);
    }

    @PostMapping("/update")
    public Result<?> update(@RequestBody KaoyanSubject subject) {
        service.update(subject);
        return Result.ok("修改科目成功", null);
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id,
                            @RequestParam(defaultValue = "false") boolean force) {
        service.delete(id, force);
        return Result.ok(force ? "科目及回收站中的笔记已一并删除" : "删除科目成功", null);
    }
}
