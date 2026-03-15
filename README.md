# 🎭 Playwright E2E Skill: Java Spring Edition

> 这是一个专为 Java Spring B/S 架构系统设计的 Antigravity 自动化测试 Skill。它通过 Page Object Model (POM) 和数据驱动测试 (DDT) 模式，显著降低了编写和维护 E2E 测试的门槛。

## 🌟 核心特性

- **自动化初始化**: 一键生成目录结构、Maven 配置及 Playwright 基础类。
- **项目深度感知**: 自动扫描 Spring Boot 技术栈，匹配最适合的 Selector 策略。
- **协作式脚本生成**: 只需提供 HTML 源码，即可自动生成 Page Object 和测试类。
- **工业级最佳实践**:
  - 自动管理登录 Session (`storageState`)。
  - 完善的参数化测试支持 (JSON Dataset)。
  - 内置截图报告和失败现场捕获。

## 📁 资源分布

- **`skill/playwright-e2e-test/`**: Skill 核心定义。
  - `templates/`: 经过多路优化的 Java 模板代码。
  - `examples/`: 包含 PetClinic 实例（录入、搜索、编辑、关联对象创建）。
- **`workflows/`**: 经过组织的斜杠命令集 (`e2e-init`, `e2e-analyze`, `e2e-first-test`, `e2e-run`)。

## 🚀 部署指南

要在新项目中使用此 Skill，请执行以下两步：

1. **安装 Skill**: 将 `skill/playwright-e2e-test` 目录复制到新项目的 `.agent/skills/` 中。
2. **安装 Workflows**: 将 `workflows/` 下的所有 `.md` 文件复制到新项目的 `.agent/workflows/` 中。

---

## 📅 版本更新

- **v1.1.0** (Current):
  - 新增 `waitForNavigation` 及 URL 正则匹配优化。
  - 补充了“编辑表单”和“关联对象”案例。
  - 统一了斜杠命令命名空间 (`e2e-`)。
- **v1.0.0**: 初始版本发布。
