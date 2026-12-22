// Author: jinshuyu_
package com.yanji.zhihui.controller;

import com.yanji.zhihui.common.Result;
import com.yanji.zhihui.entity.KaoyanNote;
import com.yanji.zhihui.service.KaoyanNoteService;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 考研笔记核心控制器：CRUD + 多条件筛选 + 三个 AI 按钮 */
@RestController
@RequestMapping("/api/business/note")
public class KaoyanNoteController {

    private final KaoyanNoteService service;

    public KaoyanNoteController(KaoyanNoteService service) {
        this.service = service;
    }

    /** 多条件筛选：subjectId / tagId / keyword / starred 均为可选 */
    @GetMapping("/list")
    public Result<List<KaoyanNote>> list(@RequestParam(required = false) Long subjectId,
                                         @RequestParam(required = false) Long tagId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Integer starred,
                                         @RequestParam(required = false) String mastery) {
        Map<String, Object> params = new HashMap<>();
        params.put("subjectId", subjectId);
        params.put("tagId", tagId);
        params.put("keyword", keyword);
        params.put("starred", starred);
        params.put("mastery", mastery);
        return Result.ok(service.findByCondition(params));
    }

    @GetMapping("/detail")
    public Result<KaoyanNote> detail(@RequestParam Long id) {
        return Result.ok(service.findById(id));
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody KaoyanNote note) {
        service.add(note);
        return Result.ok("笔记保存成功", null);
    }

    @PostMapping("/update")
    public Result<?> update(@RequestBody KaoyanNote note) {
        service.update(note);
        return Result.ok("笔记修改成功", null);
    }

    /** 人工编辑全部字段（含 AI 字段，修正幻觉） */
    @PostMapping("/updateAll")
    public Result<?> updateAll(@RequestBody KaoyanNote note) {
        service.updateAll(note);
        return Result.ok("修改已保存", null);
    }

    /** 外部知识点批量导入：字段由外部文件/手动填写提供，不调用 AI；返回导入/跳过/失败明细 */
    @PostMapping("/import")
    public Result<Map<String, Object>> importNotes(@RequestBody List<KaoyanNote> notes,
                                                   @RequestParam(required = false, defaultValue = "true") boolean skipDuplicate) {
        Map<String, Object> data = service.importNotes(notes, skipDuplicate);
        int imported = (int) data.getOrDefault("imported", 0);
        int skipped = (int) data.getOrDefault("skipped", 0);
        return Result.ok("导入完成：成功 " + imported + " 条" + (skipped > 0 ? "，跳过重复 " + skipped + " 条" : ""), data);
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        service.delete(id);
        return Result.ok("已移入回收站", null);
    }

    /* ===== 回收站：软删除的恢复与彻底删除 ===== */

    @GetMapping("/trash")
    public Result<List<KaoyanNote>> trash() {
        return Result.ok(service.trashList());
    }

    @PostMapping("/restore")
    public Result<?> restore(@RequestParam Long id) {
        service.restore(id);
        return Result.ok("笔记已恢复", null);
    }

    @PostMapping("/purge")
    public Result<?> purge(@RequestParam Long id) {
        service.purge(id);
        return Result.ok("已彻底删除", null);
    }

    /* ===== 批注与 AI 整理扩展 ===== */

    /** 保存用户批注（理解/口诀/记忆技巧） */
    @PostMapping("/annotation")
    public Result<?> annotation(@RequestBody Map<String, String> body) {
        Long id = Long.valueOf(body.get("id"));
        service.saveAnnotation(id, body.get("annotation"));
        return Result.ok("批注已保存", null);
    }

    /** AI 出题自测：一道选择题 + 一道简答题（含答案解析） */
    @PostMapping("/ai/quiz")
    public Result<?> quiz(@RequestParam Long id) {
        service.generateQuiz(id);
        return Result.ok("自测题已生成", null);
    }

    /** AI 背诵提纲：零散摘抄一键整理成分点提纲 */
    @PostMapping("/ai/outline")
    public Result<?> outline(@RequestParam Long id) {
        service.generateOutline(id);
        return Result.ok("背诵提纲已生成", null);
    }

    /** 混淆绑定：库内检索候选笔记（排除自身） */
    @GetMapping("/searchForConfuse")
    public Result<List<KaoyanNote>> searchForConfuse(@RequestParam(required = false) String keyword,
                                                     @RequestParam Long excludeId) {
        return Result.ok(service.searchForConfuse(keyword, excludeId));
    }

    /* ===== 三个 AI 按钮：只作用于当前笔记 ===== */

    @PostMapping("/ai/analyze")
    public Result<?> analyze(@RequestParam Long id) {
        service.analyzeNote(id);
        return Result.ok("考点解析完成，结果已保存", null);
    }

    @PostMapping("/ai/mistakeTip")
    public Result<?> mistakeTip(@RequestParam Long id) {
        service.generateMistakeTip(id);
        return Result.ok("易错提醒已生成并保存", null);
    }

    @PostMapping("/ai/confuseHint")
    public Result<?> confuseHint(@RequestParam Long id) {
        service.generateConfuseHint(id);
        return Result.ok("混淆方向提示已生成并保存", null);
    }

    /* ===== 创新点：复习闭环 ===== */

    /** 拍照/粘贴 OCR：图片转文字后由用户确认填入原文，AI 结果仅作草稿 */
    @PostMapping("/ocr")
    public Result<?> ocr(@RequestBody Map<String, String> body) {
        String text = service.ocrExtract(body.get("image"));
        Map<String, Object> data = new HashMap<>();
        data.put("text", text);
        return Result.ok("识别完成", data);
    }

    /** 星标切换：收藏重点题，列表可一键只看星标 */
    @PostMapping("/star")
    public Result<?> star(@RequestParam Long id, @RequestParam boolean starred) {
        service.toggleStar(id, starred);
        return Result.ok(starred ? "已星标" : "已取消星标", null);
    }

    /** 学习统计总览：为统计看板提供聚合数据（纯本地计算，不调 AI） */
    @GetMapping("/stats/overview")
    public Result<Map<String, Object>> statsOverview() {
        return Result.ok(service.statsOverview());
    }


    /** 今日待复习列表：由 AI 优先级驱动的复习排期 */
    @GetMapping("/review/due")
    public Result<List<KaoyanNote>> dueNotes() {
        return Result.ok(service.findDueNotes());
    }

    /** 复习反馈：记录本次掌握度，自动推算下次复习时间 */
    @PostMapping("/review/mark")
    public Result<?> markReviewed(@RequestParam Long id,
                                  @RequestParam(required = false, defaultValue = "巩固中") String mastery) {
        service.markReviewed(id, mastery);
        return Result.ok("复习记录已保存，下次复习时间已更新", null);
    }

    /** 排期可视化：预测未来几次复习的日期与间隔（本地计算，不写库、不调 AI） */
    @GetMapping("/review/plan")
    public Result<?> reviewPlan(@RequestParam Long id,
                                @RequestParam(required = false, defaultValue = "5") int steps) {
        return Result.ok(service.previewReviewPlan(id, steps));
    }
}
