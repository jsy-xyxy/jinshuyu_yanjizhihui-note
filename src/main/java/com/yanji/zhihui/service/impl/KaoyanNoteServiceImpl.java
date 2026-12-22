// Author: jinshuyu_
package com.yanji.zhihui.service.impl;

import com.yanji.zhihui.entity.KaoyanNote;
import com.yanji.zhihui.mapper.KaoyanNoteMapper;
import com.yanji.zhihui.mapper.KaoyanSubjectMapper;
import com.yanji.zhihui.service.AiClient;
import com.yanji.zhihui.service.KaoyanNoteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 考研笔记业务实现：基础 CRUD + 三个 AI 按钮。
 * AI 只处理当前单条笔记，结果落库且允许人工编辑修正幻觉。
 */
@Service
public class KaoyanNoteServiceImpl implements KaoyanNoteService {

    private final KaoyanNoteMapper mapper;
    private final KaoyanSubjectMapper subjectMapper;
    private final AiClient aiClient;

    public KaoyanNoteServiceImpl(KaoyanNoteMapper mapper, KaoyanSubjectMapper subjectMapper, AiClient aiClient) {
        this.mapper = mapper;
        this.subjectMapper = subjectMapper;
        this.aiClient = aiClient;
    }

    @Override
    public List<KaoyanNote> findByCondition(Map<String, Object> params) {
        List<KaoyanNote> list = mapper.findByCondition(params);
        if (list != null) list.forEach(this::fillCorrectionFlags);
        return list;
    }

    @Override
    public KaoyanNote findById(Long id) {
        KaoyanNote note = mapper.findById(id);
        fillCorrectionFlags(note);
        return note;
    }

    @Override
    public void fillCorrectionFlags(KaoyanNote note) {
        if (note == null) return;
        // current 与 orig 不一致 => 人工校正过
        note.setCoreCorrected(differs(note.getAiCorePoint(), note.getAiCorePointOrig()));
        note.setTypeCorrected(differs(note.getAiExamType(), note.getAiExamTypeOrig()));
        note.setLevelCorrected(differs(note.getAiReviewLevel(), note.getAiReviewLevelOrig()));
        note.setMistakeCorrected(differs(note.getAiMistakeTip(), note.getAiMistakeTipOrig()));
    }

    private static boolean differs(String current, String original) {
        return current != null && original != null && !current.trim().equals(original.trim());
    }

    @Override
    @Transactional
    public void add(KaoyanNote note) {
        // 新录入笔记（含手动填写考点）默认按未掌握起排，按优先级/题型自动给出首次复习时间
        if (note.getMasteryStatus() == null || note.getMasteryStatus().trim().isEmpty()) {
            note.setMasteryStatus("未掌握");
        }
        if (note.getNextReviewTime() == null) {
            note.setNextReviewTime(calcNextReview(note));
        }
        mapper.insert(note);
    }

    /* ===== 外部知识点批量导入：只写库、不调 AI ===== */

    @Override
    @Transactional
    public Map<String, Object> importNotes(List<KaoyanNote> notes, boolean skipDuplicate) {
        Map<String, Object> result = new HashMap<>();
        if (notes == null || notes.isEmpty()) {
            throw new IllegalArgumentException("没有可导入的知识点");
        }
        if (notes.size() > 500) {
            throw new IllegalArgumentException("单次最多导入 500 条，请分批导入");
        }

        // 已有科目 ID（校验导入数据的外键引用）
        Set<Long> subjectIds = new HashSet<>();
        for (com.yanji.zhihui.entity.KaoyanSubject s : subjectMapper.findAll()) {
            subjectIds.add(s.getId());
        }
        // 库内已有原文集合（去重用，归一化空白后比较）
        Set<String> existing = new HashSet<>();
        if (skipDuplicate) {
            List<KaoyanNote> all = mapper.findByCondition(new HashMap<>());
            if (all != null) all.forEach(n -> existing.add(normalizeForDedupe(n.getOriginalText())));
        }

        List<Map<String, Object>> failed = new ArrayList<>();
        int imported = 0, skipped = 0;
        for (int i = 0; i < notes.size(); i++) {
            KaoyanNote n = notes.get(i);
            try {
                if (n == null) throw new IllegalArgumentException("该条内容为空");
                String text = n.getOriginalText() == null ? "" : n.getOriginalText().trim();
                if (text.isEmpty()) throw new IllegalArgumentException("缺少摘抄原文");
                if (text.length() > 20000) throw new IllegalArgumentException("摘抄原文超过 20000 字，请拆分后导入");
                if (n.getSubjectId() == null || !subjectIds.contains(n.getSubjectId())) {
                    throw new IllegalArgumentException("所属科目不存在或未指定");
                }
                String source = n.getSourceInfo() == null ? "" : n.getSourceInfo().trim();
                if (source.length() > 255) throw new IllegalArgumentException("资料来源超过 255 字");
                n.setSourceInfo(source.isEmpty() ? null : source);
                n.setOriginalText(text);
                n.setTagIds(n.getTagIds() == null ? "" : n.getTagIds().trim());

                String key = normalizeForDedupe(text);
                if (skipDuplicate && !existing.add(key)) {
                    skipped++;
                    continue;
                }

                // 外部提供的考点/题型/优先级/提醒：只保留合法值
                n.setAiCorePoint(trimToNull(n.getAiCorePoint()));
                n.setAiExamType(canonicalExamType(n.getAiExamType()));
                n.setAiReviewLevel(canonicalReviewLevel(n.getAiReviewLevel()));
                n.setAiMistakeTip(trimToNull(n.getAiMistakeTip()));
                n.setAiConfuseHint(trimToNull(n.getAiConfuseHint()));

                // 导入后的初始排期：未掌握起排，按优先级给首次复习时间（必背1天/熟悉3天/了解7天）
                n.setMasteryStatus("未掌握");
                n.setReviewCount(0);
                n.setNextReviewTime(calcNextReview(n));
                mapper.insert(n);
                imported++;
            } catch (Exception e) {
                Map<String, Object> f = new HashMap<>();
                f.put("index", i + 1);
                f.put("msg", e.getMessage() == null ? "导入失败" : e.getMessage());
                String snippet = n == null || n.getOriginalText() == null ? "" : n.getOriginalText().trim().replaceAll("\\s+", " ");
                f.put("snippet", snippet.length() > 26 ? snippet.substring(0, 26) + "…" : snippet);
                failed.add(f);
            }
        }
        result.put("imported", imported);
        result.put("skipped", skipped);
        result.put("failed", failed);
        return result;
    }

    private static String trimToNull(String v) {
        if (v == null) return null;
        String t = v.trim();
        return t.isEmpty() ? null : t;
    }

    private static String normalizeForDedupe(String text) {
        return text == null ? "" : text.replaceAll("\\s+", " ").trim();
    }

    /** 外部导入题型只接受三种标准值，其它一律忽略 */
    private static String canonicalExamType(String value) {
        String v = trimToNull(value);
        if (v == null) return null;
        String n = normalizeExamType(v);
        return "选择题".equals(n) || "简答题".equals(n) || "论述题".equals(n) ? n : null;
    }

    /** 外部导入优先级只接受必背/熟悉/了解 */
    private static String canonicalReviewLevel(String value) {
        String v = trimToNull(value);
        if (v == null) return null;
        String n = normalizeReviewLevel(v);
        return "必背".equals(n) || "熟悉".equals(n) || "了解".equals(n) ? n : null;
    }

    @Override
    @Transactional
    public void update(KaoyanNote note) {
        mapper.updateById(note);
    }

    @Override
    @Transactional
    public void updateAll(KaoyanNote note) {
        // 人工编辑：整行更新，AI 字段一并写回
        mapper.updateById(note);
        mapper.updateAiFields(note);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // 软删除：移入回收站，可恢复；关联关系保留
        if (mapper.updateDeleted(id, 1) == 0) {
            throw new IllegalArgumentException("笔记不存在");
        }
    }

    @Override
    public List<KaoyanNote> trashList() {
        List<KaoyanNote> list = mapper.findDeleted();
        if (list != null) list.forEach(this::fillCorrectionFlags);
        return list;
    }

    @Override
    @Transactional
    public void restore(Long id) {
        if (mapper.updateDeleted(id, 0) == 0) {
            throw new IllegalArgumentException("笔记不存在或不在回收站中");
        }
    }

    @Override
    @Transactional
    public void purge(Long id) {
        mapper.deleteById(id); // 彻底删除：外键 ON DELETE CASCADE 自动清理关联
    }

    @Override
    @Transactional
    public void saveAnnotation(Long noteId, String annotation) {
        KaoyanNote extra = new KaoyanNote();
        extra.setId(noteId);
        // 空批注存空串而非 null：updateExtras 的 <set> 需要至少一个字段，全 null 会拼出非法 SQL
        extra.setUserAnnotation(annotation == null ? "" : annotation.trim());
        mapper.updateExtras(extra);
    }

    /** AI 出题自测：一道选择题 + 一道简答题，附答案与解析 */
    @Override
    @Transactional
    public void generateQuiz(Long noteId) {
        KaoyanNote note = mapper.findById(noteId);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        String systemPrompt = "你是考研命题专家。基于给定的摘抄原文出 2 道自测题，严格按以下格式输出，不要多余开场白：\n"
                + "【第1题·选择题】题干（含 A/B/C/D 四个选项，各占一行）\n"
                + "答案：正确选项字母及内容\n"
                + "解析：一句话说明考点\n"
                + "【第2题·简答题】题干\n"
                + "答案：分点简答（不超过4点）\n"
                + "解析：一句话说明答题思路";
        String userPrompt = "摘抄原文：" + note.getOriginalText()
                + (note.getAiCorePoint() == null ? "" : "\n核心考点：" + note.getAiCorePoint());
        String result = stripCodeFence(aiClient.chat(systemPrompt, userPrompt));
        if (result == null || result.trim().isEmpty()) {
            throw new IllegalStateException("大模型返回内容为空，请稍后重试");
        }
        KaoyanNote extra = new KaoyanNote();
        extra.setId(noteId);
        extra.setAiQuiz(result);
        mapper.updateExtras(extra);
    }

    /** AI 背诵提纲：把零散摘抄重排成分点提纲，便于背诵 */
    @Override
    @Transactional
    public void generateOutline(Long noteId) {
        KaoyanNote note = mapper.findById(noteId);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        String systemPrompt = "你是考研辅导老师。把给定的零散摘抄整理成背诵提纲：提炼 3~6 条要点，"
                + "每条一行、以「·」开头，关键词加【】突出，总字数不超过 160 字，不要多余开场白。";
        String userPrompt = "摘抄原文：" + note.getOriginalText()
                + (note.getAiCorePoint() == null ? "" : "\n核心考点：" + note.getAiCorePoint());
        String result = stripCodeFence(aiClient.chat(systemPrompt, userPrompt));
        if (result == null || result.trim().isEmpty()) {
            throw new IllegalStateException("大模型返回内容为空，请稍后重试");
        }
        KaoyanNote extra = new KaoyanNote();
        extra.setId(noteId);
        extra.setAiOutline(result);
        mapper.updateExtras(extra);
    }

    @Override
    public List<KaoyanNote> searchForConfuse(String keyword, Long excludeId) {
        return mapper.searchForConfuse(keyword, excludeId);
    }

    /** 按钮1：解析考点/题型/优先级，三项一次调用 */
    @Override
    @Transactional
    public void analyzeNote(Long noteId) {
        KaoyanNote note = mapper.findById(noteId);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        String systemPrompt = "你是考研辅导老师。请严格按三行输出，不要多余文字：\n"
                + "第一行格式：考点：<简短核心考点>\n"
                + "第二行格式：题型：选择题/简答题/论述题（三选一）\n"
                + "第三行格式：优先级：必背/熟悉/了解（三选一）";
        String userPrompt = "请分析以下考研笔记：\n摘抄原文：" + note.getOriginalText()
                + "\n资料来源：" + note.getSourceInfo();

        String result = stripCodeFence(aiClient.chat(systemPrompt, userPrompt));
        // 宽松解析：兼容全半角冒号、序号、markdown 加粗等模型输出变体
        boolean gotCore = false, gotType = false, gotLevel = false;
        String corePoint = null, examType = null, reviewLevel = null;
        for (String raw : AiClient.splitLines(result)) {
            String line = stripDecoration(raw);
            String[] kv = splitKeyValue(line);
            if (kv == null) continue;
            String key = kv[0], value = kv[1];
            if (!gotCore && (key.contains("考点"))) {
                corePoint = value; gotCore = true;
            } else if (!gotType && key.contains("题型")) {
                examType = normalizeExamType(value); gotType = true;
            } else if (!gotLevel && (key.contains("优先级") || key.contains("复习"))) {
                reviewLevel = normalizeReviewLevel(value); gotLevel = true;
            }
        }
        if (!gotCore && !gotType && !gotLevel) {
            throw new IllegalStateException("大模型返回内容无法解析，请稍后重试");
        }
        // 关键：只传本次生成的字段。若把数据库读出的完整 note 传进去，
        // 其它字段的当前值会被误写回 ai_*_orig 快照，抹掉人工校正对照。
        KaoyanNote generated = new KaoyanNote();
        generated.setId(noteId);
        if (gotCore) generated.setAiCorePoint(corePoint);
        if (gotType) generated.setAiExamType(examType);
        if (gotLevel) generated.setAiReviewLevel(reviewLevel);
        mapper.updateAiGenerated(generated); // AI 结果 + 原判快照落库

        // 复习闭环：解析出优先级后自动排下次复习时间
        if (gotLevel) {
            note.setAiReviewLevel(reviewLevel);
            note.setNextReviewTime(calcNextReview(note));
            mapper.updateReviewSchedule(note);
        }
    }

    /** 按钮2：生成易错&出题陷阱提醒 */
    @Override
    @Transactional
    public void generateMistakeTip(Long noteId) {
        KaoyanNote note = mapper.findById(noteId);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        String systemPrompt = "你是考研命题专家。针对给定知识点，指出考生高频踩坑点和概念混淆陷阱，"
                + "用简洁中文分条列出，不要超过200字。";
        String userPrompt = "知识点摘抄：" + note.getOriginalText();

        String result = stripCodeFence(aiClient.chat(systemPrompt, userPrompt));
        KaoyanNote generated = new KaoyanNote();
        generated.setId(noteId);
        generated.setAiMistakeTip(result);
        mapper.updateAiGenerated(generated); // 只更新本次字段，避免污染其它字段的校正对照
    }

    /** 按钮3：混淆方向提示（仅文字，人工确认绑定） */
    @Override
    @Transactional
    public void generateConfuseHint(Long noteId) {
        KaoyanNote note = mapper.findById(noteId);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        String systemPrompt = "你是考研辅导老师。请指出哪些类型的知识点容易与本知识点发生混淆，"
                + "给出可用于检索的关键词方向，用简洁中文描述，不要超过150字。"
                + "注意：你只需输出文字方向提示，不要尝试匹配或访问任何笔记库。";
        String userPrompt = "本笔记原文：" + note.getOriginalText()
                + "\n已提炼核心考点：" + (note.getAiCorePoint() == null ? "无" : note.getAiCorePoint());

        String result = stripCodeFence(aiClient.chat(systemPrompt, userPrompt));
        KaoyanNote generated = new KaoyanNote();
        generated.setId(noteId);
        generated.setAiConfuseHint(result);
        mapper.updateAiFields(generated);
    }

    /** 去掉模型输出的 markdown 代码围栏包裹 */
    private static String stripCodeFence(String text) {
        if (text == null) return "";
        String s = text.trim();
        if (s.startsWith("```")) {
            int firstLineEnd = s.indexOf('\n');
            if (firstLineEnd > 0) {
                s = s.substring(firstLineEnd + 1);
            }
            int fenceEnd = s.lastIndexOf("```");
            if (fenceEnd >= 0) {
                s = s.substring(0, fenceEnd);
            }
        }
        return s.trim();
    }

    /** 去掉行首序号、加粗符号、列表符号 */
    private static String stripDecoration(String raw) {
        String s = raw == null ? "" : raw.trim();
        s = s.replace("**", "").replace("__", "");
        s = s.replaceFirst("^[-*•]\\s*", "");
        s = s.replaceFirst("^\\d+[.、)]\\s*", "");
        return s.trim();
    }

    /** 按中英文冒号切分 key/value，无冒号返回 null */
    private static String[] splitKeyValue(String line) {
        int idx = line.indexOf('：');
        if (idx < 0) idx = line.indexOf(':');
        if (idx < 0) return null;
        String key = line.substring(0, idx).trim();
        String value = line.substring(idx + 1).trim();
        if (key.isEmpty() || value.isEmpty()) return null;
        return new String[]{key, value};
    }

    /** 题型归一化：选择题/简答题/论述题 */
    private static String normalizeExamType(String value) {
        String v = value.replaceAll("[《》\\s（）()]", "");
        if (v.contains("选择")) return "选择题";
        if (v.contains("简答")) return "简答题";
        if (v.contains("论述")) return "论述题";
        return value;
    }

    /** 优先级归一化：必背/熟悉/了解 */
    private static String normalizeReviewLevel(String value) {
        String v = value.replaceAll("[《》\\s（）()]", "");
        if (v.contains("必背")) return "必背";
        if (v.contains("熟悉")) return "熟悉";
        if (v.contains("了解")) return "了解";
        return value;
    }

    @Override
    public List<KaoyanNote> findDueNotes() {
        List<KaoyanNote> list = mapper.findDueNotes();
        if (list != null) list.forEach(this::fillCorrectionFlags);
        return list;
    }

    @Override
    @Transactional
    public void markReviewed(Long noteId, String masteryStatus) {
        KaoyanNote note = mapper.findById(noteId);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        note.setMasteryStatus(normalizeMastery(masteryStatus));
        // SQL 中 review_count 同步 +1，作为间隔算法的增长指数
        note.setReviewCount((note.getReviewCount() == null ? 0 : note.getReviewCount()) + 1);
        note.setNextReviewTime(calcNextReview(note));
        mapper.updateReview(note);
    }

    /** 复习排期可视化：用同一套间隔算法正向推演未来 N 次复习，不调 AI、不写库 */
    @Override
    public List<Map<String, Object>> previewReviewPlan(Long noteId, int steps) {
        KaoyanNote note = mapper.findById(noteId);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        if (steps < 1) steps = 5;
        if (steps > 8) steps = 8;
        String level = note.getAiReviewLevel() == null ? "" : note.getAiReviewLevel();
        int baseDays = baseInterval(level);
        int done = note.getReviewCount() == null ? 0 : note.getReviewCount();

        List<Map<String, Object>> plan = new ArrayList<>();
        long cursor = System.currentTimeMillis();
        if (note.getNextReviewTime() != null && note.getNextReviewTime().getTime() > cursor) {
            cursor = note.getNextReviewTime().getTime();
        }
        // 推演假设每次「巩固中」，呈现典型复习曲线
        for (int i = 1; i <= steps; i++) {
            double rawDays = intervalDays(baseDays, "巩固中", done + i);
            double days = Math.round(rawDays * 10) / 10.0; // 保留一位小数
            cursor += Math.round(days * 24 * 60 * 60 * 1000);
            Map<String, Object> item = new HashMap<>();
            item.put("step", i);
            item.put("intervalDays", days);
            item.put("date", new Date(cursor));
            item.put("mastery", "巩固中");
            plan.add(item);
        }
        return plan;
    }

    private static String normalizeMastery(String value) {
        if (value == null) return "巩固中";
        if (value.contains("掌握") && !value.contains("未")) return "已掌握";
        if (value.contains("未")) return "未掌握";
        if (value.contains("巩固")) return "巩固中";
        return "巩固中";
    }

    /**
     * 间隔重复算法（借鉴艾宾浩斯遗忘曲线与 SM-2 简化思想）：
     * 基础间隔由 AI 优先级定（必背1/熟悉3/了解7天），
     * interval = base × growth^reviewCount，增长因子由掌握度定（已掌握2.2/巩固中1.6/未掌握0.6清零）。
     */
    private static Date calcNextReview(KaoyanNote note) {
        String level = note.getAiReviewLevel() == null ? "" : note.getAiReviewLevel();
        String mastery = note.getMasteryStatus() == null ? "" : note.getMasteryStatus();
        int repetitions = note.getReviewCount() == null ? 0 : note.getReviewCount();
        double days = intervalDays(baseInterval(level), mastery, repetitions);
        return new Date(System.currentTimeMillis() + Math.round(days * 24 * 60 * 60 * 1000));
    }

    /** 基础间隔：必背1天 / 熟悉3天 / 了解或未解析7天 */
    private static int baseInterval(String level) {
        if (level.contains("必背")) return 1;
        if (level.contains("熟悉")) return 3;
        return 7;
    }

    @Override
    public String ocrExtract(String imageDataUrl) {
        return aiClient.chatVision("你是考研笔记的文字录入助手，只负责忠实转写图片中的文字。", imageDataUrl);
    }

    @Override
    public void toggleStar(Long id, boolean starred) {
        if (mapper.updateStarred(id, starred ? 1 : 0) == 0) {
            throw new IllegalStateException("笔记不存在或已删除");
        }
    }

    @Override
    public Map<String, Object> statsOverview() {
        // 数据量为个人笔记规模，直接全量查出后内存聚合，避免逐项 COUNT 往返
        List<KaoyanNote> all = mapper.findByCondition(new HashMap<>());
        Map<String, Object> r = new HashMap<>();
        r.put("total", all.size());

        int parsed = 0, starred = 0, reviews = 0, reviewed = 0, todayReviewed = 0, must = 0, fam = 0, know = 0;
        Map<String, Integer> mastery = new HashMap<>();
        mastery.put("未掌握", 0); mastery.put("巩固中", 0); mastery.put("已掌握", 0);
        Map<String, Integer> bySubject = new HashMap<>();
        // 各优先级下的掌握情况：total 总数 / solid 已巩固（巩固中+已掌握）/ mastered 已掌握
        Map<String, Map<String, Integer>> levelMastery = new HashMap<>();
        for (String l : new String[]{"必背", "熟悉", "了解"}) {
            Map<String, Integer> lm = new HashMap<>();
            lm.put("total", 0); lm.put("solid", 0); lm.put("mastered", 0);
            levelMastery.put(l, lm);
        }
        java.text.SimpleDateFormat dayFmt = new java.text.SimpleDateFormat("yyyy-MM-dd");
        java.util.Calendar cal = java.util.Calendar.getInstance();
        String today = dayFmt.format(cal.getTime());
        java.util.Set<String> activeDays = new java.util.HashSet<>();
        Map<String, Integer> created = new HashMap<>();
        Map<String, Integer> due = new HashMap<>();

        for (KaoyanNote n : all) {
            if (n.getAiCorePoint() != null && !n.getAiCorePoint().trim().isEmpty()) parsed++;
            if (n.getStarred() != null && n.getStarred() == 1) starred++;
            if (n.getReviewCount() != null && n.getReviewCount() > 0) { reviews += n.getReviewCount(); reviewed++; }
            String lv = n.getAiReviewLevel();
            if ("必背".equals(lv)) must++; else if ("熟悉".equals(lv)) fam++; else if ("了解".equals(lv)) know++;
            String ms = n.getMasteryStatus();
            mastery.merge(ms, 1, Integer::sum);
            if (lv != null && levelMastery.containsKey(lv)) {
                Map<String, Integer> lm = levelMastery.get(lv);
                lm.merge("total", 1, Integer::sum);
                if ("巩固中".equals(ms) || "已掌握".equals(ms)) lm.merge("solid", 1, Integer::sum);
                if ("已掌握".equals(ms)) lm.merge("mastered", 1, Integer::sum);
            }
            String sub = n.getSubjectName() != null ? n.getSubjectName() : "未分类";
            bySubject.merge(sub, 1, Integer::sum);
            String cd = dayFmt.format(n.getCreateTime());
            created.merge(cd, 1, Integer::sum);
            activeDays.add(cd);
            // 复习也算学习活跃：用最后复习时间补记活跃日，并统计今日已复习条数
            if (n.getLastReviewTime() != null) {
                String rd = dayFmt.format(n.getLastReviewTime());
                activeDays.add(rd);
                if (rd.equals(today)) todayReviewed++;
            }
            if (n.getNextReviewTime() != null) {
                due.merge(dayFmt.format(n.getNextReviewTime()), 1, Integer::sum);
            }
        }

        // 连续学习天数：从今天（或昨天，允许今天还没学）往前数连续有录入或复习记录的天数
        int streak = 0;
        cal = java.util.Calendar.getInstance();
        if (!activeDays.contains(today)) cal.add(java.util.Calendar.DAY_OF_YEAR, -1);
        while (activeDays.contains(dayFmt.format(cal.getTime()))) {
            streak++;
            cal.add(java.util.Calendar.DAY_OF_YEAR, -1);
        }

        // 近14天录入 + 未来14天到期，补齐空缺天
        List<Map<String, Object>> createdTrend = new ArrayList<>();
        List<Map<String, Object>> dueTrend = new ArrayList<>();
        for (int i = 13; i >= 0; i--) {
            cal = java.util.Calendar.getInstance();
            cal.add(java.util.Calendar.DAY_OF_YEAR, -i);
            String d = dayFmt.format(cal.getTime());
            Map<String, Object> m = new HashMap<>();
            m.put("date", d); m.put("count", created.getOrDefault(d, 0));
            createdTrend.add(m);
        }
        for (int i = 0; i < 14; i++) {
            cal = java.util.Calendar.getInstance();
            cal.add(java.util.Calendar.DAY_OF_YEAR, i);
            String d = dayFmt.format(cal.getTime());
            Map<String, Object> m = new HashMap<>();
            m.put("date", d); m.put("count", due.getOrDefault(d, 0));
            dueTrend.add(m);
        }

        r.put("parsed", parsed);
        r.put("starred", starred);
        r.put("totalReviews", reviews);
        r.put("reviewed", reviewed);
        r.put("todayReviewed", todayReviewed);
        r.put("levelMastery", levelMastery);
        r.put("streakDays", streak);
        r.put("level", java.util.Map.of("必背", must, "熟悉", fam, "了解", know));
        r.put("mastery", mastery);
        r.put("bySubject", bySubject);
        r.put("createdTrend", createdTrend);
        r.put("dueTrend", dueTrend);
        return r;
    }

    /** 间隔核心公式：与 calcNextReview、previewReviewPlan 共用，保证排期与预测曲线一致 */
    private static double intervalDays(int baseDays, String mastery, int repetitions) {
        if (mastery != null && mastery.contains("未")) {
            // 从未复习（如新录入/导入）：按基础间隔 1/3/7 天
            // 复习后仍没记住：在基础间隔上缩短为 0.6 倍，重新加密，且不再放大
            double days = repetitions <= 0 ? baseDays : baseDays * 0.6;
            return Math.max(0.5, Math.min(60, days));
        }
        double growth = (mastery != null && mastery.contains("已掌握")) ? 2.2 : 1.6; // 已掌握快速拉长 / 巩固中温和增长
        double days = baseDays * Math.pow(growth, repetitions);
        return Math.max(0.5, Math.min(60, days)); // 最短半天、最长 60 天
    }
}
