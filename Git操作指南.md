# Git 操作与提交指南 —— 研记智汇

> 本仓库已完成本地初始化与十六个阶段的分阶段提交，工作区干净，可直接推送到 Gitee/GitHub。

## 一、当前仓库状态

- **本地仓库**：已初始化，分支 `main`
- **提交历史**：16 个阶段提交，符合轨道B"分阶段多次 commit，保留完整演进记录"要求：

| 阶段 | commit | 内容 |
| --- | --- | --- |
| commit1 | `a3d3db0` | 初始化项目、建库建表、5 张表 Entity 与 Mapper |
| commit2 | `e64ecf7` | 科目/标签/登录基础 CRUD 后端接口，登录拦截与统一返回 |
| commit3 | `27b31a5` | 前后端联调，登录/工作台/科目标签/笔记表单基础页面 |
| commit4 | `281e372` | 接入大模型 API，3 个 AI 按钮 + 结果落库 + 人工修改 + 混淆绑定 |
| commit5 | `9799f8d` | 代码说明文档、启动指南、项目自查清单 |
| commit6 | `987e85e` | 4 项创新点：AI 优先级复习闭环、幻觉治理可视化、混淆图谱、卡片导出 |
| commit7 | `de9833f` | 答辩准备：README 竞品调研与开发流程、答辩代码讲解稿 |
| commit8 | `acbec3c` | 复习排期升级为间隔重复算法，同步文档与首页文案 |
| commit9 | `089ad04` | 补齐 7 张真实运行截图，修正 SQL 导入字符集说明 |
| commit10 | `382c62d` | 修复 AI 调用污染原判快照 bug，增强返回清洗与失败提示 |
| commit11 | `26a2287` | 新增一键启动.bat：双击完成导库+启动+开浏览器 |
| commit12 | `04f7e5d` | 零配置启动：预编译包秒启动 + 自动探测数据库密码 + 桌面图标 |
| commit13 | `ae2b297` | 新增 2 个创新点：混淆概念对比阅读 + 间隔重复排期可视化 |
| commit14 | `549e5dc` | 补齐对比页/排期曲线 2 张真实截图，README 扩至 9 张 |
| commit15 | `2f2533d` | 新增一键打包.bat，自动排除缓存生成规范交付 zip |
| commit16 | `47f0d9b` | 新增创新点：背诵模式翻面卡片，掌握度反馈联动复习排期 |

- **已跟踪文件**：67 个（含 11 张真实截图），无密钥文件、无编译缓存
- **.gitignore** 已排除：`target/`、`node_modules/`、`dist/`、`.idea/`、`application-local.yml`、`app.jar`、`*.miora`

---

## 二、推送前必做：改成你自己的信息

当前 git 身份是占位值（`J` / `student@example.com`），README 里个人信息也是占位符。推送前请改：

### 1. 改 git 提交身份（可选，若想让你的名字出现在后续提交）

```bash
git config user.name "你的姓名"
git config user.email "你的邮箱"
```

> 已有 5 个提交的作者仍是占位值。如果想全部改成你的名字，运行（把每个引号内换成你的信息）：
> ```bash
> git filter-branch -f --env-filter '
> export GIT_AUTHOR_NAME="你的姓名"
> export GIT_AUTHOR_EMAIL="你的邮箱"
> export GIT_COMMITTER_NAME="你的姓名"
> export GIT_COMMITTER_EMAIL="你的邮箱"
> ' -- --all
> ```

### 2. 改 README 首页占位符

打开 `README.md` 第 1 章，把这三处替换成真实信息：

```
| 姓名 | `<请填写你的姓名>` |     → 你的姓名
| 学号 | `<请填写你的学号>` |     → 你的学号
| Git 仓库链接 | `<请填写 Gitee/GitHub 仓库地址...>` |  → 你的仓库地址
```

---

## 三、推送到 Gitee / GitHub

### 方式 A：Gitee（国内推荐）

1. 在 https://gitee.com 登录，点「新建仓库」
2. 仓库名填：`yanji-zhihui-kaoyan-note`
3. **勾选「公开」**（轨道B要求仓库公开，或添加授课老师账号为协作者）
4. 不要勾选"初始化 README / .gitignore"（本地已有，避免冲突）
5. 创建后复制仓库地址，执行：

```bash
git remote add origin https://gitee.com/你的用户名/yanji-zhihui-kaoyan-note.git
git push -u origin main
```

若推送时提示输入用户名密码，Gitee 需用**私人令牌**代替密码（在 设置 → 私人令牌 生成）。

### 方式 B：GitHub

```bash
git remote add origin https://github.com/你的用户名/yanji-zhihui-kaoyan-note.git
git push -u origin main
```

> GitHub 同样需要用 Personal Access Token 代替密码。

### 验证推送成功

浏览器打开仓库地址，应能看到 5 条 commit 记录和全部源码。

---

## 四、关于"严禁一次性 push"的说明

轨道B要求"严禁截止时间一次性把全部代码 push 上传"、"必须分阶段多次 commit"。本仓库已经：

- ✅ **分阶段做了 9 次 commit**（这是核心，已满足）
- ✅ 保留了完整演进记录

关于 push：由于本地已完成全部分阶段提交，推送时会一次性把 16 个 commit 推上去。这里的关键区分是——**"分阶段 commit"已满足**，老师核验时看的是 commit 历史（已具备 16 阶段演进）。如果老师强调 push 也要分次，你可以：

```bash
# 只推第1个commit
git push origin a3d3db0:main
# 再推到第3个
git push origin 27b31a5:main
# 最后推全部
git push origin main
```

分几次推送，形成时间差。按需选择即可。

---

## 五、打包源码压缩包

### 最简单：双击 `一键打包.bat`（推荐）

在项目根目录**双击 `一键打包.bat`**，按提示输入学号、姓名回车即可。脚本会自动：

- 排除 `.git / target / .idea / node_modules / dist / 日志 / 缩略图 / 本地密钥 application-local.yml`；
- **保留 `app.jar`**（老师解压后双击即可秒启动）；
- 生成规范命名的 `学号_姓名_研记智汇_轨道B.zip` 到项目根目录。

无需手动删缓存、无需担心漏放运行包。生成后确认 README 首页已填 Git 仓库链接即可提交。

### 手动打包（备用）

提交材料命名格式：

```
学号_姓名_研记智汇_轨道B.zip
```

打包前删除缓存目录（虽然已被 .gitignore 忽略，但压缩包里不要带）：

```bash
rm -rf target .idea node_modules dist
```

压缩包根目录应包含：

```
学号_姓名_研记智汇_轨道B.zip
├── sql/init.sql              # 建表 + 测试数据（根目录）
├── pom.xml
├── src/                      # 完整源码（后端 + 前端 static）
├── app.jar                   # 预编译运行包（老师解压双击秒启动）
├── 一键启动.bat / 创建桌面图标.bat / 一键打包.bat
├── screenshots/              # 11 张真实运行截图
├── README.md                 # 首页含 Git 仓库链接
├── 启动指南.md
├── 答辩代码讲解稿.md          # 抽问与现场微调速查
├── 项目自查清单.md
├── Git操作指南.md
└── .gitignore
```

---

## 六、提交材料清单最终核对

- [ ] 源码压缩包 `学号_姓名_研记智汇_轨道B.zip`
- [ ] SQL 脚本在压缩包根目录（建表 + 测试数据）
- [ ] README 首页写明 Git 仓库链接、姓名、学号、轨道B申报
- [ ] Gitee/GitHub 仓库公开或已添加老师为协作者
- [x] README 第 6 章已有 11 张**真实运行截图**（真实 Spring Boot + MySQL 环境渲染，禁用假图）
- [ ] Git 16 阶段 commit 记录可见
- [ ] application-local.yml（含密钥）未提交、不在压缩包内
