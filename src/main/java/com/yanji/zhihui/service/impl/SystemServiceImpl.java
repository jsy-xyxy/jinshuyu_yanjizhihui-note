// Author: jinshuyu_
package com.yanji.zhihui.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yanji.zhihui.entity.Admin;
import com.yanji.zhihui.entity.KaoyanNote;
import com.yanji.zhihui.entity.KaoyanSubject;
import com.yanji.zhihui.entity.NoteConfuseRelation;
import com.yanji.zhihui.entity.NoteTag;
import com.yanji.zhihui.mapper.SystemMapper;
import com.yanji.zhihui.service.AiClient;
import com.yanji.zhihui.service.SystemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/** 系统级服务实现：配置/连通性/备份/恢复 */
@Service
public class SystemServiceImpl implements SystemService {

    private static final Logger log = LoggerFactory.getLogger(SystemServiceImpl.class);
    private static final String BACKUP_VERSION = "1.0";

    private final SystemMapper mapper;
    private final AiClient aiClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${ai.api-key:}") private String apiKey;
    @Value("${ai.base-url:}") private String baseUrl;
    @Value("${ai.model:}") private String model;
    @Value("${ai.vision-model:}") private String visionModel;

    public SystemServiceImpl(SystemMapper mapper, AiClient aiClient) {
        this.mapper = mapper;
        this.aiClient = aiClient;
    }

    @Override
    public Map<String, Object> config() {
        Map<String, Object> r = new HashMap<>();
        r.put("model", model);
        r.put("visionModel", visionModel == null ? "" : visionModel);
        // 接口地址只回域名主机，避免把完整路径里的敏感信息暴露
        r.put("baseUrl", maskBaseUrl(baseUrl));
        r.put("keyConfigured", apiKey != null && !apiKey.trim().isEmpty());
        r.put("backupVersion", BACKUP_VERSION);
        return r;
    }

    /** 只保留协议+主机，隐藏路径部分 */
    private String maskBaseUrl(String url) {
        if (url == null || url.trim().isEmpty()) return "";
        try {
            java.net.URI u = java.net.URI.create(url);
            return u.getScheme() + "://" + u.getHost() + (u.getPort() > 0 ? ":" + u.getPort() : "");
        } catch (Exception e) {
            return "已配置";
        }
    }

    @Override
    public String testAiConnection() {
        String reply = aiClient.chat("你是一个连通性测试助手。", "只回复两个字：正常");
        return reply == null ? "" : reply.trim().replaceAll("\\s+", " ").substring(0, Math.min(60, reply.trim().length()));
    }

    @Override
    public Map<String, Object> exportBackup() {
        Map<String, Object> r = new HashMap<>();
        r.put("format", "yanji-zhihui-backup");
        r.put("version", BACKUP_VERSION);
        r.put("exportedAt", new Date());
        r.put("noteCount", mapper.countNotes());
        Map<String, Object> data = new HashMap<>();
        data.put("admins", mapper.listAllAdmins());
        data.put("subjects", mapper.listAllSubjects());
        data.put("tags", mapper.listAllTags());
        data.put("notes", mapper.listAllNotes());
        data.put("relations", mapper.listAllRelations());
        r.put("data", data);
        return r;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> restoreBackup(Map<String, Object> payload) {
        if (payload == null) throw new IllegalArgumentException("备份文件为空");
        String format = str(payload.get("format"));
        if (!"yanji-zhihui-backup".equals(format)) {
            throw new IllegalArgumentException("不是研记智汇备份文件（format 不匹配）");
        }
        String version = str(payload.get("version"));
        if (!BACKUP_VERSION.equals(version)) {
            throw new IllegalArgumentException("备份版本不兼容：" + version + "，当前仅支持 " + BACKUP_VERSION);
        }
        Object dataObj = payload.get("data");
        if (!(dataObj instanceof Map)) throw new IllegalArgumentException("备份缺少 data 数据段");

        Map<String, Object> data = (Map<String, Object>) dataObj;
        List<Admin> admins = convertList(data.get("admins"), Admin.class);
        List<KaoyanSubject> subjects = convertList(data.get("subjects"), KaoyanSubject.class);
        List<NoteTag> tags = convertList(data.get("tags"), NoteTag.class);
        List<KaoyanNote> notes = convertList(data.get("notes"), KaoyanNote.class);
        List<NoteConfuseRelation> relations = convertList(data.get("relations"), NoteConfuseRelation.class);

        if (admins.isEmpty()) throw new IllegalArgumentException("备份中没有管理员账号，拒绝恢复（否则将无法登录）");
        if (subjects.isEmpty() && !notes.isEmpty()) throw new IllegalArgumentException("备份中没有科目但有笔记，数据不完整");

        // 引用完整性校验：避免恢复后产生指向不存在记录的孤儿数据
        Set<Long> subjectIds = subjects.stream().map(KaoyanSubject::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> noteIds = notes.stream().map(KaoyanNote::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        for (KaoyanNote n : notes) {
            if (n.getId() == null || n.getSubjectId() == null) throw new IllegalArgumentException("备份中存在缺少主键或科目的笔记");
            if (!subjectIds.contains(n.getSubjectId())) throw new IllegalArgumentException("笔记 #" + n.getId() + " 指向不存在的科目 #" + n.getSubjectId());
        }
        for (NoteConfuseRelation rel : relations) {
            if (rel.getNoteIdA() == null || rel.getNoteIdB() == null) throw new IllegalArgumentException("混淆关系缺少笔记ID");
            if (!noteIds.contains(rel.getNoteIdA()) || !noteIds.contains(rel.getNoteIdB())) {
                throw new IllegalArgumentException("混淆关系指向不存在的笔记，数据不完整");
            }
        }

        log.info("开始恢复备份：{} 科目 / {} 标签 / {} 笔记 / {} 关系", subjects.size(), tags.size(), notes.size(), relations.size());

        // 外键顺序：先清子表，再清父表；插入时反之
        mapper.clearRelations();
        mapper.clearNotes();
        mapper.clearSubjects();
        mapper.clearTags();
        mapper.clearAdmins();

        for (Admin a : admins) mapper.insertAdmin(a);
        for (KaoyanSubject s : subjects) mapper.insertSubject(s);
        for (NoteTag t : tags) mapper.insertTag(t);
        for (KaoyanNote n : notes) mapper.insertNote(n);
        for (NoteConfuseRelation r : relations) mapper.insertRelation(r);

        Map<String, Object> result = new HashMap<>();
        result.put("admins", admins.size());
        result.put("subjects", subjects.size());
        result.put("tags", tags.size());
        result.put("notes", notes.size());
        result.put("relations", relations.size());
        return result;
    }

    private String str(Object o) { return o == null ? "" : String.valueOf(o); }

    private <T> List<T> convertList(Object raw, Class<T> type) {
        if (raw == null) return new ArrayList<>();
        if (!(raw instanceof List)) throw new IllegalArgumentException("备份数据段格式错误：" + type.getSimpleName());
        try {
            // 用运行时实际类型构造 CollectionType，避免 TypeReference<T> 的泛型擦除
            return objectMapper.convertValue(raw,
                objectMapper.getTypeFactory().constructCollectionType(List.class, type));
        } catch (Exception e) {
            throw new IllegalArgumentException("备份数据格式错误：" + type.getSimpleName());
        }
    }
}
