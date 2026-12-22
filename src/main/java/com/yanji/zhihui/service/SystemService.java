// Author: jinshuyu_
package com.yanji.zhihui.service;

import java.util.Map;

/** 系统级服务：配置状态、连通性测试、全量备份与恢复 */
public interface SystemService {

    /** 当前运行配置（密钥只回是否配置，绝不回明文） */
    Map<String, Object> config();

    /** 用一次极短对话测试大模型连通性 */
    String testAiConnection();

    /** 导出全量数据备份（含回收站软删笔记） */
    Map<String, Object> exportBackup();

    /** 从备份文件恢复全量数据，返回恢复统计 */
    Map<String, Object> restoreBackup(Map<String, Object> payload);

    /** 学情诊断：基于真实统计数据单次调用大模型，生成可执行建议 */
    String studyDiagnosis(Map<String, Object> stats);
}
