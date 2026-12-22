// Author: jinshuyu_
package com.yanji.zhihui.controller;

import com.yanji.zhihui.common.Result;
import com.yanji.zhihui.service.SystemService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** 系统级接口：配置状态、连通性、全量备份与恢复 */
@RestController
@RequestMapping("/api/business/system")
public class SystemController {

    private final SystemService service;

    public SystemController(SystemService service) {
        this.service = service;
    }

    /** 当前运行配置（密钥仅回是否配置，不回明文） */
    @GetMapping("/config")
    public Result<?> config() {
        return Result.ok(service.config());
    }

    /** 连通性测试：一次极短对话，仅返回模型回复摘要 */
    @PostMapping("/ai-test")
    public Result<?> aiTest() {
        return Result.ok("大模型连接正常", service.testAiConnection());
    }

    /** 全量备份导出（含回收站软删笔记） */
    @GetMapping("/backup")
    public Result<?> backup() {
        return Result.ok(service.exportBackup());
    }

    /** 从备份文件恢复（覆盖当前数据，前端需二次确认） */
    @PostMapping("/restore")
    public Result<?> restore(@RequestBody Map<String, Object> payload) {
        return Result.ok("备份已恢复", service.restoreBackup(payload));
    }

    /** 学情诊断：基于统计数据单次调用大模型生成建议 */
    @PostMapping("/diagnosis")
    public Result<?> diagnosis(@RequestBody Map<String, Object> stats) {
        return Result.ok("诊断完成", service.studyDiagnosis(stats));
    }
}
