package com.yanji.zhihui.service.impl;

import com.yanji.zhihui.entity.KaoyanNote;
import com.yanji.zhihui.mapper.KaoyanNoteMapper;
import com.yanji.zhihui.service.AiClient;
import com.yanji.zhihui.service.KaoyanNoteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考研笔记业务实现 —— 基础 CRUD + 三个 AI 智能按钮。
 *
 * 关键设计：AI 只处理当前单条笔记（noteId 定位），返回结果立即落库，
 * 前端展示的 ai_* 字段均可人工编辑修改，修正大模型幻觉。
 */
@Service
public class KaoyanNoteServiceImpl implements KaoyanNoteService {

    private final KaoyanNoteMapper mapper;
    private final AiClient aiClient;

    public KaoyanNoteServiceImpl(KaoyanNoteMapper mapper, AiClient aiClient) {
        this.mapper = mapper;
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
        // current 非空、orig 非空且两者不一致 => 判定为人工校正过
        note.setCoreCorrected(differs(note.getAiCorePoint(), note.getAiCorePointOrig()));
        note.setTypeCorrected(differs(note.getAiExamType(), note.getAiExamTypeOrig()));
        note.setLevelCorrected(differs(note.getAiReviewLevel(), note.getAiReviewLevelOrig()));
        note.setMistakeCorrected(differs(note.getAiMistakeTip(), note.getAiMistakeTipOrig()));
    }

    /** 判断 current 与 orig 是否存在实质差异（人工校正） */
    private static boolean differs(String current, String original) {
        return current != null && original != null && !current.trim().equals(original.trim());
    }

    @Override
    @Transactional
    public void add(KaoyanNote note) {
        mapper.insert(note);
    }

    @Override
    @Transactional
    public void update(KaoyanNote note) {
        mapper.updateById(note);
    }

    @Override
    @Transactional
    public void updateAll(KaoyanNote note) {
        // 人工编辑：整行更新，AI 字段一并写回，用于修正幻觉
        mapper.updateById(note);
        mapper.updateAiFields(note);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        mapper.deleteById(id); // 关联表外键 ON DELETE CASCADE 自动清理
    }

    @Override
    public List<KaoyanNote> searchForConfuse(String keyword, Long excludeId) {
        return mapper.searchForConfuse(keyword, excludeId);
    }

    /** 按钮1：解析考点 / 题型 / 优先级，三项一次调用，按行解析后落库 */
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
        // 宽松解析：兼容全角/半角冒号、"核心考点"、行首序号、markdown 加粗等模型常见输出变体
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
        // 三项都没解析到：明确报错，避免按钮点了没反应被误认为故障
        if (!gotCore && !gotType && !gotLevel) {
            throw new IllegalStateException("大模型返回内容无法解析，请稍后重试");
        }
        // 关键：只把本次真正生成并解析成功的字段交给 updateAiGenerated，
        // 绝不能把从数据库读出的完整 note（含其它字段当前值）传进去，
        // 否则会把其它字段的人工校正值错误写回 ai_*_orig 原判快照，抹掉幻觉治理对照。
        KaoyanNote generated = new KaoyanNote();
        generated.setId(noteId);
        if (gotCore) generated.setAiCorePoint(corePoint);
        if (gotType) generated.setAiExamType(examType);
        if (gotLevel) generated.setAiReviewLevel(reviewLevel);
        mapper.updateAiGenerated(generated); // 仅本次字段：AI 结果 + 原判快照同时落库

        // 复习闭环：解析出优先级后自动排下次复习时间（必背1天/熟悉3天/了解7天）
        if (gotLevel) {
            note.setAiReviewLevel(reviewLevel); // 用本次新解析的优先级参与排期计算
            note.setNextReviewTime(calcNextReview(note));
            mapper.updateReviewSchedule(note);
        }
    }

    /** 按钮2：生成易错&出题陷阱提醒，落库到 ai_mistake_tip */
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
        // 只更新本次字段的 current 与 orig 快照，避免污染其它字段的人工校正对照
        KaoyanNote generated = new KaoyanNote();
        generated.setId(noteId);
        generated.setAiMistakeTip(result);
        mapper.updateAiGenerated(generated);
    }

    /** 按钮3：潜在混淆知识点方向提示，落库到 ai_confuse_hint（仅文字，人做最终绑定） */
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
        // 与其它两个按钮一致：只更新本次字段，避免误覆盖其它字段
        KaoyanNote generated = new KaoyanNote();
        generated.setId(noteId);
        generated.setAiConfuseHint(result);
        mapper.updateAiFields(generated); // AI 结果落库
    }

    /* ========== AI 输出清洗辅助方法 ========== */

    /**
     * 去掉模型常见的 markdown 代码围栏包裹，例如 ```markdown ... ```。
     * 部分模型会把整段回答放进代码块，直接落库会在前端显示多余的 ``` 字样。
     */
    private static String stripCodeFence(String text) {
        if (text == null) return "";
        String s = text.trim();
        if (s.startsWith("```")) {
            int firstLineEnd = s.indexOf('\n');
            if (firstLineEnd > 0) {
                s = s.substring(firstLineEnd + 1); // 去掉首行 ```语言标记
            }
            int fenceEnd = s.lastIndexOf("```");
            if (fenceEnd >= 0) {
                s = s.substring(0, fenceEnd);      // 去掉结尾 ```
            }
        }
        return s.trim();
    }

    /** 去掉行首序号、markdown 加粗符号、列表符号 */
    private static String stripDecoration(String raw) {
        String s = raw == null ? "" : raw.trim();
        s = s.replace("**", "").replace("__", "");
        s = s.replaceFirst("^[-*•]\\s*", "");          // - / * / • 列表符
        s = s.replaceFirst("^\\d+[.、)]\\s*", "");     // 1. / 1、/ 1)
        return s.trim();
    }

    /** 按中英文冒号切分成 key/value；无冒号返回 null */
    private static String[] splitKeyValue(String line) {
        int idx = line.indexOf('：');
        if (idx < 0) idx = line.indexOf(':');
        if (idx < 0) return null;
        String key = line.substring(0, idx).trim();
        String value = line.substring(idx + 1).trim();
        if (key.isEmpty() || value.isEmpty()) return null;
        return new String[]{key, value};
    }

    /** 把题型归一到三个枚举值之一，识别不到则保留原值 */
    private static String normalizeExamType(String value) {
        String v = value.replaceAll("[《》\\s（）()]", "");
        if (v.contains("选择")) return "选择题";
        if (v.contains("简答")) return "简答题";
        if (v.contains("论述")) return "论述题";
        return value;
    }

    /** 把优先级归一到三个枚举值之一 */
    private static String normalizeReviewLevel(String value) {
        String v = value.replaceAll("[《》\\s（）()]", "");
        if (v.contains("必背")) return "必背";
        if (v.contains("熟悉")) return "熟悉";
        if (v.contains("了解")) return "了解";
        return value;
    }

    /* ========== 创新点：复习闭环 ========== */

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
        // 校验掌握度取值，非法值归一为「巩固中」
        String status = normalizeMastery(masteryStatus);
        note.setMasteryStatus(status);
        // 本次复习算作新一轮，供间隔算法计算增长指数；SQL 中 review_count 同步 +1
        note.setReviewCount((note.getReviewCount() == null ? 0 : note.getReviewCount()) + 1);
        note.setNextReviewTime(calcNextReview(note));
        mapper.updateReview(note);
    }

    /**
     * 创新点：复习排期可视化 —— 预测未来若干次复习的日期与间隔。
     * 用同一套间隔重复算法正向推演，让用户直观看到「记得越牢、间隔越长」的曲线。
     * 只做本地确定性计算，不调用 AI、不写库、不新增表。
     *
     * @param noteId 笔记ID
     * @param steps  预测次数（1-8）
     * @return 每次复习的序号、间隔天数、预计日期，以及假设的掌握度
     */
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
        // 若已排期且尚未到期，从排期日作为起点向后推演，保持与首页「今日待复习」一致
        if (note.getNextReviewTime() != null && note.getNextReviewTime().getTime() > cursor) {
            cursor = note.getNextReviewTime().getTime();
        }
        // 推演时假设每次都评为「巩固中」（growth=1.6），呈现典型复习曲线
        for (int i = 1; i <= steps; i++) {
            double rawDays = intervalDays(baseDays, "巩固中", done + i);
            double days = Math.round(rawDays * 10) / 10.0; // 保留一位小数，避免浮点尾数影响展示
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

    /** 掌握度归一化 */
    private static String normalizeMastery(String value) {
        if (value == null) return "巩固中";
        if (value.contains("掌握") && !value.contains("未")) return "已掌握";
        if (value.contains("未")) return "未掌握";
        if (value.contains("巩固")) return "巩固中";
        return "巩固中";
    }

    /**
     * 间隔重复调度算法（借鉴艾宾浩斯遗忘曲线与 SM-2 的简化思想）：
     * 1. 基础间隔由 AI 优先级决定：必背 1 天 / 熟悉 3 天 / 了解 7 天；
     * 2. 每成功复习一次，间隔按增长因子指数放大：interval = base × growth^reviewCount；
     * 3. 增长因子由掌握度决定：已掌握 2.2、巩固中 1.6、未掌握 0.6 且清零累积重新加密；
     * 4. 封顶 60 天，避免间隔过长导致完全遗忘；最短 0.5 天。
     *
     * 相比固定间隔，这体现了「记得越牢、复习越稀疏；没记住就加密」的记忆规律，
     * 也是本系统除 AI 能力之外的一个可讲解的真实算法点。
     */
    private static Date calcNextReview(KaoyanNote note) {
        String level = note.getAiReviewLevel() == null ? "" : note.getAiReviewLevel();
        String mastery = note.getMasteryStatus() == null ? "" : note.getMasteryStatus();
        int repetitions = note.getReviewCount() == null ? 0 : note.getReviewCount();
        double days = intervalDays(baseInterval(level), mastery, repetitions);
        return new Date(System.currentTimeMillis() + Math.round(days * 24 * 60 * 60 * 1000));
    }

    /** 基础间隔：AI 优先级决定（必背1天 / 熟悉3天 / 了解或未解析7天） */
    private static int baseInterval(String level) {
        if (level.contains("必背")) return 1;
        if (level.contains("熟悉")) return 3;
        return 7;
    }

    /**
     * 间隔核心公式：interval = base × growth^repetitions，封顶 60 天、最短半天。
     * 掌握度决定增长因子：未掌握 0.6 且清零累积、已掌握 2.2、其余 1.6。
     * 抽成独立方法供 calcNextReview 与 previewReviewPlan 共用，保证「实际排期」与「预测曲线」算法一致。
     */
    private static double intervalDays(int baseDays, String mastery, int repetitions) {
        double growth;
        int reps = repetitions;
        if (mastery != null && mastery.contains("未")) {
            growth = 0.6;
            reps = 0;             // 没记住：清零累积，回到短间隔重新加密
        } else if (mastery != null && mastery.contains("已掌握")) {
            growth = 2.2;         // 记得牢：间隔快速拉长
        } else {
            growth = 1.6;         // 巩固中或未设置：温和增长
        }
        double days = baseDays * Math.pow(growth, reps);
        return Math.max(0.5, Math.min(60, days)); // 最短半天、最长 60 天
    }
}
