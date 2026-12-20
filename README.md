# 研记智汇 —— 考研考点智能摘抄整理系统

> **作品名称**：研记智汇 —— 考研考点智能摘抄整理系统
> **开发模式**：轨道B（AI 辅助开发）
> **技术栈**：Spring Boot + Spring MVC + MyBatis + MySQL + 原生 HTML/CSS/JS

---

## 第 1 章 基本信息与开发模式申报

| 项目 | 内容 |
| --- | --- |
| 姓名 | `<请填写你的姓名>` |
| 学号 | `<请填写你的学号>` |
| 作品名称 | 研记智汇 —— 考研考点智能摘抄整理系统 |
| 开发模式 | **轨道B（AI 辅助开发）** |
| Git 仓库链接 | `<请填写 Gitee/GitHub 仓库地址，必须写在文档首页>` |

**开发情况说明（如实申报）**：
本系统的业务方案由本人构思并确定——面向考研备考场景，把大模型能力嵌入「笔记整理」这一具体业务流程，而不是做一个通用笔记系统或孤立聊天窗口。在编码阶段，我借助 AI 工具辅助生成后端分层代码、Mapper SQL 与前端页面的初稿；随后我逐行阅读并人工修改了业务逻辑（如混淆关系的规范化绑定、AI 字段的局部更新策略、科目删除前的笔记占用校验），并大规模调整了前端布局、配色与文案，去除了 AI 模板常见的宣传式设计痕迹。所有智能能力均作用于单条业务笔记，AI 输出落库且支持人工校正。本作品为本人独立完成的新项目，未提交任何竞赛现成旧项目。

---

## 第 2 章 系统概述与创意亮点

### 2.1 系统定位与业务流程

面向考研备考人员，专门归集**教材摘抄、真题题干、错题片段**，并把智能能力全部嵌入笔记业务，不存在独立聊天窗口。

管理员登录系统后，先维护考研科目与复习标签；然后录入摘抄原文、填写资料来源（教材页码 / 真题年份题号）、选择科目与标签。笔记保存后，可在详情页调用三个 AI 按钮：

1. **智能解析**：自动提炼核心考点、预判考察题型、输出复习优先级；
2. **易错提醒**：生成该知识点的出题陷阱与高频踩坑点；
3. **混淆提示**：给出「哪些类型的知识点容易与本条混淆」的文字方向。

用户根据混淆提示，用系统内置搜索检索库内笔记，**人工确认**真正存在混淆关系的笔记并绑定；之后两条笔记可互相跳转、对比阅读。系统支持按科目、标签多条件筛选。**所有 AI 生成内容都支持人工编辑修改，用于修正大模型幻觉。**

### 2.2 解决的现实痛点

- 大段课本摘抄手工归纳考点耗时，考生难以快速判断「怎么考、要不要背」；
- 命题人常设的概念混淆陷阱，靠自己复习容易漏掉；
- 考研中大量易混淆概念（栈/队列、进程/线程）分散在不同笔记里，缺少对比关联。

### 2.3 创意亮点

1. 录入摘抄后借助大模型自动提炼核心考点、预判题型、输出复习优先级，帮助考生区分背诵权重；
2. AI 生成易错与出题陷阱提醒，贴合考研做题实际；
3. 针对易混淆概念痛点，AI 只输出**混淆方向提示**，由**人工确认**建立笔记关联，兼顾亮点与数据准确性；
4. 全部 AI 输出持久化存入 MySQL，并支持人工编辑校正；智能功能深度嵌入笔记流程，不是摆设聊天窗口。

### 2.4 进阶创新点（紧扣加分项）

> 以下六项均**复用已有 AI 结果或业务数据**，不新增数据表、不批量调用大模型、不设独立聊天窗口，严格符合轨道 B 约束。

1. **AI 优先级驱动的复习闭环 + 间隔重复算法**：AI 生成的「复习优先级」不再是一次性展示，而是驱动真实复习计划。工作台首页直达「今日待复习」，用户复习后填写掌握度，系统用**间隔重复算法**（借鉴艾宾浩斯遗忘曲线与 SM-2 简化思想）推算下次时间：
   `interval = 基础间隔 × 增长因子^复习次数`，基础间隔由 AI 优先级决定（必背 1 天 / 熟悉 3 天 / 了解 7 天），增长因子由掌握度决定（已掌握 2.2 / 巩固中 1.6 / 未掌握 0.6 且清零累积），封顶 60 天。它体现「记得越牢、复习越稀疏；没记住就加密」的记忆规律——既是 AI 结论驱动日常复习的闭环，也是本系统**可现场讲解的真实算法点**。
2. **幻觉治理可视化**：AI 生成时同时保存 `ai_*_orig` 原始快照与 current 值；人工编辑只改 current、保留快照。详情页对改动字段显示「已人工校正」标记与「AI 原判 → 当前值」对照。把「处理大模型幻觉」的工程意识做成**看得见、可核验**的界面证据，答辩重点加分。
3. **混淆关系图谱**：详情页把人工绑定的混淆关系渲染成 SVG 关系网（当前笔记为中心、混淆笔记为卫星节点），节点可点击跳转对比。纯前端渲染已有关系数据，属于业务数据可视化而非装饰。
4. **Anki 风格复习卡片导出**：一键将当前笔记导出为制表符分隔的卡片文本（正面=考点、背面=原文+陷阱、附标签），可直接导入 Anki 等记忆软件，贴合考研背诵场景。
5. **混淆概念对比阅读**：图谱节点和关系列表均可进入独立的对比页，把两条混淆笔记的考点、题型、优先级、易错陷阱、原文**并排对照**，取值不同的维度整行高亮。每个字段标注「已核验」（人工校正过、可信度更高）或「AI」（未经人工校正），让「处理幻觉」对用户可见——把 README 中承诺的「绑定后可对比阅读」真正落地成业务闭环。
6. **复习排期可视化**：详情页用 SVG 折线 + 柱状图展示由**同一套间隔重复算法**正向推演的未来 5 次复习曲线（如 1.6→2.6→4.1→6.6→10.5 天），直观呈现「记得越牢、间隔越长」。预测与实际排期共用 `intervalDays()` 核心公式，保证算法一致；纯本地计算、不调 AI、不写库，是可现场演示的算法看点。
7. **背诵模式（卡片翻转 + 掌握度反馈）**：将「今日待复习」队列转化为逐张翻面卡片——正面显示 AI 提炼的核心考点遮住原文，主动回忆后再翻面核对原文、易错陷阱与混淆方向；支持空格翻面、方向键切卡。核对后按「没记住 / 巩固中 / 记住了」反馈，**直接写入复习排期并联动间隔重复算法**调整下次间隔，形成「AI 排期 → 背诵 → 反馈 → 再排期」的完整学习闭环。卡片内容全部来自用户自己摘抄与 AI 已落库的解析结果，不新增 AI 调用、不生成题目；依据主动回忆（active recall）记忆原理，贴合考研反复背诵的真实场景。

**已明确舍弃的第三梯队选做内容**：自测题目生成、语义检索（不做，控制开发难度）。

### 2.5 竞品调研与开发流程

> 按老师口述的标准流程执行：**业务创意由本人先构思，AI 只用于发散灵感和辅助编码**。方案确定后才调研同类产品，人工打磨前端设计，最后把智能能力嵌入业务流程。

**（1）开发流程**

| 步骤 | 本人主导的工作 | AI 的辅助作用 | 产出 |
| --- | --- | --- | --- |
| ① 构思业务创意 | 从考研复习真实痛点出发，确定「教材摘抄 / 真题错题归集 + 考点智能解析」这一具体场景，不做通用笔记系统 | 仅用于发散可能的功能点 | 系统定位（见 2.1） |
| ② 筛选功能范围 | 人工保留第一、二梯队功能，主动舍弃自测题目生成、语义检索 | 给出候选清单 | 功能清单 |
| ③ 竞品调研 | 打开同类笔记 / 背诵类产品的列表页、详情页、复习计划页，人工提炼布局与配色可取之处 | 参考调研截图，不凭空生成设计 | 见下方调研表 |
| ④ 打磨方案与原型 | 确定 5 张表结构、三个 AI 按钮的触发时机、「AI 提示 + 人工确认绑定」的交互 | 辅助画草图 | 表结构 + 页面草图 |
| ⑤ 生成代码初稿 | —— | 按分层生成 Entity / Mapper / Service / Controller 与页面初稿 | 可编译的初版工程 |
| ⑥ 人工大规模修改 | 逐行改业务逻辑（规范化绑定、AI 字段局部更新、删除保护、异常分类提示）；重写前端布局、配色与文案 | —— | 最终代码 |
| ⑦ 补齐边界与智能嵌入 | 补 Loading / 空状态 / 表单校验 / 操作反馈；AI 输出落库且可人工校正，用优先级驱动复习计划 | —— | 完整可运行系统 |

**（2）竞品调研记录**

> **填写提示**：下表是调研记录模板。请替换为你**实际打开看过的**同类产品与页面，并贴上真实截图。老师口述明确要求「找同类 APP / 网页截图喂给 AI 参考」，答辩时可能追问参考了谁、借鉴了什么，不要填写没看过的产品。

| 参考产品 / 页面 | 观察点 | 借鉴到本系统 | 截图 |
| --- | --- | --- | --- |
| 笔记类工具（如语雀 / Notion 的「笔记列表 + 详情」） | 左侧条件筛选、右侧详情，信息层级清晰，无多余装饰 | 工作台首页直达真实列表；详情页分区展示原文与 AI 结果 | `<贴上你实际查看的截图>` |
| 背诵类 App（如墨墨 / 扇贝的「今日复习」） | 首页第一屏就是当日待复习任务，按紧急程度排序 | 「今日待复习」区块，必背优先、到期早的优先 | `<贴上你实际查看的截图>` |
| 记忆卡片工具（如 Anki） | 正面问题、背面答案的卡片结构 | 复习卡片导出（正面=考点，背面=原文+陷阱） | `<贴上你实际查看的截图>` |

**前端设计取舍**：参考上述产品「信息优先」的思路，采用中文简洁标题、中性灰白配色、留白与分隔线组织内容；**刻意不用**英文装饰眉标、彩色胶囊标签、紫蓝霓虹渐变、宣传式卡片堆砌和 Emoji 堆砌。打开页面即是真实业务数据，不做欢迎 Banner。

---

## 第 3 章 技术架构与目录结构

### 3.1 技术栈

| 层次 | 技术 | 版本 |
| --- | --- | --- |
| 后端框架 | Spring Boot | 2.7.18 |
| Web 层 | Spring MVC | 随 Spring Boot |
| 持久层 | MyBatis | 2.3.1 |
| 数据库 | MySQL | 8.x |
| 前端 | 原生 HTML + CSS + JavaScript | 无框架 |
| 构建工具 | Maven | 3.6+ |
| 运行环境 | JDK | 8 / 17 |

### 3.2 后端分层

严格遵循 `Controller → Service → Mapper → Entity` 四层：

- **Controller**：接收 HTTP 请求、参数校验、返回统一 `Result`；
- **Service**：业务逻辑（AI 调用、混淆绑定校验、删除保护等），接口与实现分离；
- **Mapper**：MyBatis 数据访问，接口 + XML 分离；
- **Entity**：与 5 张表对应的实体。
- **common / config**：统一返回 `Result`、登录拦截器 `LoginInterceptor`、Web 配置 `WebConfig`。

### 3.3 目录结构

```
yanji-zhihui-kaoyan-note/
├── sql/init.sql                          # 建表语句 + 基础测试数据（压缩包根目录也放一份）
├── screenshots/                          # 11 张系统真实运行截图（README 第 6 章引用）
├── pom.xml                               # Maven 依赖
├── .gitignore                            # 忽略 target/.idea/密钥文件
├── app.jar                               # 预编译运行包（双击秒启动，不进 Git，打包 zip 时保留）
├── README.md                             # 本文档
├── 一键启动.bat                           # Windows 双击即启动（自动探测密码+导库+秒启动+开浏览器）
├── 创建桌面图标.bat                       # 双击一次，在桌面生成启动图标
├── 一键打包.bat                           # 双击填学号姓名，自动排除缓存生成规范命名的交付zip
├── 启动指南.md                            # 一键启动 + 手动备用 + 常见问题
├── Git操作指南.md                         # 分阶段提交历史 + 推送 Gitee/GitHub 步骤
├── 答辩代码讲解稿.md                      # 核心代码逐段讲解 + 抽问Q&A + 现场微调速查
├── 项目自查清单.md                        # 轨道B开发自查
└── src/main/
    ├── java/com/yanji/zhihui/
    │   ├── YanjiZhihuiApplication.java   # 启动类
    │   ├── common/Result.java            # 统一返回包装
    │   ├── config/                       # 登录拦截 + Web 配置
    │   ├── entity/                       # 5 个实体类
    │   ├── mapper/                       # 5 个 Mapper 接口
    │   ├── service/                      # Service 接口 + AiClient 大模型客户端
    │   │   └── impl/                     # Service 实现（含 3 个 AI 按钮逻辑）
    │   └── controller/                   # 5 个 Controller
    └── resources/
        ├── application.yml               # 主配置（密钥留空/占位）
        ├── application-local.yml         # 本地密钥配置（.gitignore 忽略，勿提交）
        ├── mapper/                       # 5 个 Mapper XML
        └── static/                       # 前端页面（原生 HTML/CSS/JS）
            ├── css/app.css               # 统一样式（清爽中性，去 AI 模板味）
            ├── js/api.js                 # 请求封装 + 401 跳登录 + toast/确认/loading
            ├── login.html                # 登录页
            ├── index.html                # 笔记工作台首页（直达真实数据 + 多条件筛选）
            ├── note-detail.html          # 笔记详情 + 3 个 AI 按钮 + 人工编辑 + 混淆绑定 + 排期可视化
            ├── compare.html              # 混淆概念对比阅读（并排对照 + 差异高亮 + 可信度标记）
            ├── recite.html               # 背诵模式（翻面卡片 + 掌握度反馈联动复习排期）
            ├── note-form.html            # 新增/编辑笔记表单（含 AI 字段人工修改）
            └── subject-tag.html          # 考研科目与复习标签管理
```

> 说明：前端页面已全部完成，放在 `src/main/resources/static/` 下，由 Spring Boot 直接托管。所有数据经 `/api/**` 接口从后端获取，无写死假数据；未登录访问业务接口由后端返回 401，前端自动跳转登录页。页面补齐了加载、空数据、表单校验、成功/失败反馈等交互状态，配色清爽中性，规避了 AI 模板常见通病。

### 3.4 架构图

```mermaid
flowchart TB
    FE[前端页面 原生HTML/JS] -->|Ajax JSON| C[Controller]
    C --> S[Service 业务逻辑]
    S --> M[Mapper 数据访问]
    M --> DB[(MySQL 5张表)]
    S --> AI[AiClient 大模型API]
    AI -->|文字结果| S
    S -->|落库 ai_* 字段| DB
    C -->|Result 统一返回| FE
```

---

## 第 4 章 核心代码与设计说明

### 4.1 数据库关键表字段说明

共 **5 张表**，严格符合硬性约束：

| 表名 | 作用 | 关键字段 |
| --- | --- | --- |
| `admin` | 管理员账号 | username、password |
| `kaoyan_subject` | 考研科目 | subject_name、sort_no |
| `note_tag` | 复习标签 | tag_name、tag_color |
| `kaoyan_note` | 笔记核心 | subject_id、tag_ids、original_text、source_info、5 个 `ai_*` 字段、4 个 `ai_*_orig` 快照、4 个复习字段 |
| `note_confuse_relation` | 混淆关联 | note_id_a、note_id_b（唯一索引防重复） |

**设计说明**：

- 笔记与标签是多对多关系，但为遵守「共 5 张表」约束，采用 `tag_ids`（逗号分隔）存储，查询用 `FIND_IN_SET`，用 `GROUP_CONCAT` 聚合展示标签名。这是本系统在表数量硬约束下的取舍。
- `ai_core_point / ai_exam_type / ai_review_level / ai_mistake_tip / ai_confuse_hint` 五个字段全部落库，且允许人工 UPDATE，解决「AI 输出只显示不落库」和「模型幻觉无法修正」两个扣分点。
- **幻觉治理**：`ai_core_point_orig / ai_exam_type_orig / ai_review_level_orig / ai_mistake_tip_orig` 保存 AI 原始输出快照，人工编辑只改 current 值；后端 `fillCorrectionFlags` 比对两者生成校正标记，前端展示对照。关键正确性保证：三个 AI 按钮调用 `updateAiGenerated` 时**只传入本次生成字段**（而非整条笔记），避免把其它字段的人工校正值错误写回 `_orig` 快照、抹掉校正标记；按钮1 解析不出任何字段时明确报错，不会静默覆盖。
- **复习闭环**：`mastery_status`（掌握度）、`last_review_time`、`next_review_time`、`review_count` 四个字段支持由 AI 优先级驱动的复习排期，全部加在 `kaoyan_note` 表内，**未新增第 6 张表**。

### 4.2 核心代码片段

**（1）AI 调用大模型并落库**（`KaoyanNoteServiceImpl.analyzeNote`）：

```java
String result = aiClient.chat(systemPrompt, userPrompt);   // 调用大模型（当前单条笔记）
for (String raw : AiClient.splitLines(result)) {           // 宽松解析：兼容全/半角冒号、序号、markdown
    String line = stripDecoration(raw);
    String[] kv = splitKeyValue(line);
    if (kv[0].contains("考点")) corePoint = kv[1];
    else if (kv[0].contains("题型")) examType = normalizeExamType(kv[1]);
    else if (kv[0].contains("优先级")) reviewLevel = normalizeReviewLevel(kv[1]);
}
mapper.updateAiGenerated(note);   // current 与 orig 快照同时落库（幻觉对照基准）
if (gotLevel) {                    // 复习闭环：由优先级自动排下次复习
    note.setNextReviewTime(calcNextReview(reviewLevel, masteryStatus));
    mapper.updateReviewSchedule(note);
}
```

要点：只传入**当前笔记**的原文与来源；system prompt 规定严格三行格式，便于稳定解析；结果落库而非只在前端展示。

**（2）AI 字段局部更新**（`KaoyanNoteMapper.xml`）：

```xml
<update id="updateAiFields">
  UPDATE kaoyan_note
  <set>
    <if test="aiCorePoint != null">ai_core_point = #{aiCorePoint},</if>
    ...
  </set>
  WHERE id = #{id}
</update>
```

要点：只更新非空的 `ai_*` 字段，避免某个按钮覆盖其他按钮已生成或人工改过的内容。

**（3）混淆关系规范化绑定**（`NoteConfuseRelationServiceImpl.bind`）：

```java
long a = Math.min(noteIdA, noteIdB);   // 小ID放 A，避免 (A,B)/(B,A) 重复
long b = Math.max(noteIdA, noteIdB);
if (mapper.countRelation(a, b) > 0) throw new IllegalStateException("已绑定");
mapper.insert(relation);
```

要点：**AI 只给文字提示，人做最终确认绑定**；规范化顺序 + 唯一索引双重防重复。

**（4）间隔重复调度算法**（`KaoyanNoteServiceImpl.calcNextReview`）：

```java
int baseDays = level.contains("必背") ? 1 : (level.contains("熟悉") ? 3 : 7);
int repetitions = note.getReviewCount() == null ? 0 : note.getReviewCount();
double growth = mastery.contains("未") ? 0.6
              : mastery.contains("已掌握") ? 2.2 : 1.6;
if (mastery.contains("未")) repetitions = 0;   // 没记住：清零重新加密
double days = Math.max(0.5, Math.min(60, baseDays * Math.pow(growth, repetitions)));
return new Date(System.currentTimeMillis() + Math.round(days * 24 * 60 * 60 * 1000));
```

要点：借鉴艾宾浩斯遗忘曲线与 SM-2 简化思想的**间隔重复算法**。AI 优先级提供初始间隔，复习次数提供指数，掌握度决定增长因子；「未掌握」清零累积避免欠账越滚越大，60 天封顶避免长期不复习。完全本地计算，不调用 AI、不新增表。

### 4.3 AI 接口调用逻辑小结

三个按钮都走同一条链路：Controller 接收 `noteId` → Service 读取该笔记 → 拼接 prompt 调 `AiClient.chat()`（OpenAI 兼容协议，适配 DeepSeek 等）→ 解析文本 → `updateAiFields` 落库 → 前端详情页刷新展示。全程只处理单条笔记，不做全库批量运算。

---

## 第 5 章 环境配置与运行指南

### 5.0 最简单启动：双击 `一键启动.bat`（Windows）

在项目根目录**双击 `一键启动.bat`** 即可，无需手动敲任何命令、无需改任何配置。脚本全自动完成：探测 MySQL 及其密码 → 首次自动导入数据库（含 Windows 中文字符集处理）→ 用预编译包 `app.jar` 秒启动后端（约 7 秒）→ 自动打开浏览器登录页。看到「启动完成」后用 `admin / 123456` 登录即可。停止服务只需关闭后端窗口。

- 想连找文件都省了：双击 `创建桌面图标.bat`，桌面会出现「研记智汇」图标，以后双击图标即可启动。
- 换机器不用改配置：脚本会自动尝试常见 MySQL 密码；密码不在常见列表里时，用记事本在脚本探测列表里加一行即可。
- 如需使用三个 AI 按钮，在脚本里填 `AI_API_KEY` 后重新启动；不填不影响登录、CRUD、筛选与混淆绑定。
- 详细步骤与常见问题见 `启动指南.md`。以下 5.1–5.4 为手动方式，供了解原理或脚本不适用时使用。

### 5.1 版本要求

- JDK：8 或 17
- Maven：3.6+
- MySQL：8.x
- Node.js：仅前端若改用 Vue 时需要（本系统前端为原生 HTML/JS，非必需）

### 5.2 数据库导入

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/init.sql
```

导入后得到数据库 `yanji_zhihui` 及 5 张表、基础测试数据。演示账号：`admin / 123456`。

> Windows 中文系统下 `--default-character-set=utf8mb4` 不可省略，否则中文默认值会导致建表报 `Invalid default value` 错误（实测验证）。

### 5.3 配置修改

1. 修改 `src/main/resources/application.yml` 中的数据库连接（用户名/密码按本机 MySQL 调整）；
2. **本地新建** `src/main/resources/application-local.yml`，填入大模型密钥（该文件已被 `.gitignore` 忽略，严禁提交）：

```yaml
ai:
  api-key: 你的真实密钥
  base-url: https://api.deepseek.com
  model: deepseek-chat
```

> 不填密钥时，基础 CRUD 与登录等功能仍可正常运行；只有三个 AI 按钮需要有效密钥。

### 5.4 启动命令

```bash
# 后端（在项目根目录）
mvn spring-boot:run
# 或打包后运行
mvn clean package -DskipTests
java -jar target/yanji-zhihui-kaoyan-note-1.0.0.jar
```

后端启动后访问 `http://localhost:8080/login.html`。前端页面放在 `src/main/resources/static/` 下，由 Spring Boot 直接托管，前后端通过 `/api/**` 接口真实联调，无写死假数据。

---

## 第 6 章 系统运行截图

> **说明**：以下 11 张均为**系统真实运行截图**——由 Spring Boot 后端连接真实 MySQL 数据库（导入 `sql/init.sql` 的测试数据）后，在浏览器中实际操作渲染所得，非原型图、非拼接假图。

**图 6-1 登录页**

账号密码登录，密码错误有明确提示。演示账号 `admin / 123456`。

![图6-1 登录页](screenshots/6-1-login.png)

**图 6-2 首页工作台（登录后直达真实业务数据）**

登录后不做欢迎 Banner，直接展示「今日待复习」（由 AI 优先级与间隔重复算法排期）、多条件筛选栏与笔记列表。所有数据来自后端接口。

![图6-2 工作台](screenshots/6-2-workbench.png)

**图 6-3 考研科目与复习标签管理**

两个 Tab 分别维护科目与标签；新增与编辑均通过独立弹窗完成（名称必填、回车提交、ESC/遮罩关闭），与列表操作互不干扰；删除被笔记引用的标签会被拦截并提示。

![图6-3 科目标签管理](screenshots/6-3-subject-tag.png)

**图 6-4 笔记列表与多条件筛选**

选择「数据结构」科目后按条件过滤笔记，可叠加标签与关键词组合筛选。

![图6-4 多条件筛选](screenshots/6-4-note-filter.png)

**图 6-5 笔记详情（AI 解析后 + 幻觉治理对照）**

展示摘抄原文、来源、科目标签、复习进度；AI 五字段全部落库显示，其中核心考点与优先级显示「已人工校正」徽章及「AI 原判 → 当前值」对照框，下方是三个 AI 按钮。

![图6-5 笔记详情AI解析](screenshots/6-5-note-detail-ai.png)

**图 6-6 混淆提示与人工绑定（含关系图谱）**

AI 给出混淆方向提示，用户在库中检索并人工确认绑定；下方 SVG 图谱展示当前笔记与混淆笔记的关联，节点可点击跳转，列表支持解绑。

![图6-6 混淆绑定与图谱](screenshots/6-6-confuse-bind.png)

**图 6-7 人工编辑 AI 字段（修正幻觉）**

编辑笔记时可手动修改全部 AI 生成字段（考点/题型/优先级/易错提醒），用于修正大模型幻觉；保存后详情页即显示校正标记。

![图6-7 人工编辑AI字段](screenshots/6-7-ai-edit.png)

**图 6-8 混淆概念对比阅读（创新点）**

从混淆关系进入对比页，将「栈」与「队列」两条笔记并排对照：8 个对比维度中 6 个存在差异（黄色高亮），每个字段标注「已核验」（人工校正过）或「AI」，把幻觉治理从后台字段变成用户看得见的信息。

![图6-8 混淆对比阅读](screenshots/6-8-compare.png)

**图 6-9 复习排期可视化（创新点）**

笔记详情页的「复习排期预测」卡片，用折线+柱状展示未来 5 次复习（1.6→2.6→4.1→6.6→10.5 天），直观呈现「记得越牢、间隔越长」的间隔重复规律；预测曲线与实际排期共用同一套算法公式。上方同时可见「已人工校正」徽章与 AI 原判对照。

![图6-9 复习排期可视化](screenshots/6-9-review-plan.png)

**图 6-10 背诵模式 · 卡片正面（创新点）**

工作台「开始背诵」进入：正面只显示 AI 提炼的核心考点与来源，遮住原文，先主动回忆再翻面；进度 1/3，底部三个掌握度按钮反馈后直接写入复习排期。

![图6-10 背诵模式正面](screenshots/6-10-recite-front.png)

**图 6-11 背诵模式 · 翻面核对（创新点）**

翻面后核对：摘抄原文 + AI 落库的易错陷阱与混淆方向；反馈「没记住」会缩短间隔并让该笔记尽快重现，「记住了」则拉长间隔。

![图6-11 背诵模式翻面](screenshots/6-11-recite-back.png)
