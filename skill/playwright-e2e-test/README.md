# Playwright E2E 测试框架使用指南 (Skill README)

本指南旨在帮助开发者快速上手机使用 Playwright E2E 自动化测试框架。该框架基于 **Java + Maven + Playwright**，遵循 **Page Object Model (POM)** 设计模式。

---

## 🚀 快速开始

使用本 Skill 分为四个核心阶段：**初始化、项目分析、首个菜单协作、持续生成**。

### 阶段 1：初始化环境
**操作内容**：创建目录结构、生成基础类、配置 Maven。

*   **开发者对 AI 说**：
    > "请执行 `/e2e-init` 初始化 E2E 测试环境。"
*   **AI 的动作**：
    1. 在 `src/test/java/e2e` 创建标准目录。
    2. 生成 `BaseE2ETest`、`BasePage` 等基础类。
    3. 在 `pom.xml` 中添加 `e2e` profile 和依赖排除逻辑。
*   **预期结果**：
    1. 项目根目录下出现 `.agent/workflows/` 相关文件。
    2. `src/test/java/e2e/base/` 下出现核心 Java 文件。
    3. 执行 `mvn compile` 依然成功（证明排除逻辑生效）。

### 阶段 2：项目技术分析
**操作内容**：AI 自动扫描项目，确定的技术栈（如 Thymeleaf/JSP）和定位策略。

*   **开发者对 AI 说**：
    > "请执行 `/e2e-analyze` 分析项目并生成技术档案。"
*   **AI 的动作**：
    1. 扫描 `src/main/resources` 确定模板引擎。
    2. 扫描 `Controller` 确定路由和页面类型。
    3. 生成 `src/test/resources/e2e/project_profile.md` (技术档案)。
    4. 生成 `src/test/resources/e2e/menu_inventory.md` (初始菜单清单)。
*   **预期结果**：
    1. `project_profile.md` 中正确识别出 Spring Boot 版本、CSS 框架等。
    2. `menu_inventory.md` 列出了系统的核心菜单及 URL。

### 阶段 3：首个菜单协作测试 (关键)
**操作内容**：以一个具体菜单为例（推荐录入表单类），AI 提供代码。

*   **开发者对 AI 说**：
    > "开始 `/e2e-first-test`。我选择菜单：[菜单名] (URL: [URL])。"
*   **AI 的动作**：
    1. 提示你打开浏览器，复制该页面的 **OuterHTML** 给它。
    2. **根据 HTML 源码** 生成精准的 `Page Object`。
    3. 生成配套的 `E2ETest` 和 `dataset.json`。
    4. 提示你运行测试。
*   **开发者运行命令**：
    `mvn test -Pe2e -Dtest=[TestClassName]`
*   **预期结果**：
    1. 浏览器自动打开并模拟操作。
    2. `src/test/resources/e2e/reports/` 下生成带截图的报告。
    3. `menu_inventory.md` 中该菜单状态变为 ✅。

### 阶段 4：持续生成与运行 (Workflow 化)
**操作内容**：AI 总结前三阶段经验，生成一个本项目专属的 `create_scripts_workflow.md`。

*   **开发者对 AI 说**：
    > "根据成功案例，生成 `create_scripts_workflow.md` 用于后续脚本开发。"
*   **AI 的动作**：
    1. 记录本项目最佳的 Selector 策略（如：`优先使用 Thymeleaf 生成的 id`）。
    2. 记录特殊的等待逻辑。
    3. 以后你只需说 "为 [新菜单] 生成脚本"，AI 就会按照此 Workflow 执行。

---

## 🛠 进阶技巧

### 1. 登录 Session 复用
如果系统需要登录，框架默认在 `BaseE2ETest` 中处理：
- 首次运行会自动打开登录页。
- 登录成功后 session 会保存在 `src/test/resources/e2e/auth/auth.json`。
- 后续所有测试将直接复用该文件，无需重复登录。

### 2. 数据驱动 (DDT)
测试数据与脚本分离。如果你需要测试多种输入（如：正常、长度超限、必填项缺失）：
- 在 `src/test/resources/e2e/data/` 下创建多个 JSON。
- `Test` 类会自动加载该目录下所有匹配的 JSON 进行参数化运行。

### 3. 查看报告
每次运行都会在 `target/e2e-reports/` (或配置目录) 下生成汇总：
- 包含每个步骤的截图。
- 失败时自动截取错误现场。

---

## ❓ 常见问题

- **Q: 为什么运行测试时报浏览器缺失？**
  - **A**: 首次运行需下载二进制。请执行 `mvn test -Pe2e` 或手动执行 Playwright 安装命令。
- **Q: 为什么 `mvn compile` 报错说找不到 com.microsoft.playwright？**
  - **A**: 因为你没有激活 profile。正常业务开发请直接 `mvn compile`，E2E 测试请始终带上 `-Pe2e`。
- **Q: Selector 稍微变了怎么办？**
  - **A**: 只需修改对应的 `Page Object` 类中的常量字符串，无需改动测试逻辑。
