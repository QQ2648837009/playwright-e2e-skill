# Playwright E2E Skill Project

这是一个独立维护的 Antigravity Skill 项目，专门用于 Java Spring B/S 系统的 Playwright E2E 自动化测试。

## 项目结构

- **`skill/`**: 包含 Skill 定义、README、基础模板和示例代码。
- **`workflows/`**: 包含配套的斜杠命令工作流。

## 维护说明

由于 workflows 与 IDE 的 Slash Commands 深度绑定，在将此 Skill 应用到新项目时：
1. 请将 `skill/playwright-e2e-test` 复制到目标项目的 `.agent/skills/` 下。
2. 请将 `workflows/*.md` 复制到目标项目的 `.agent/workflows/` 下。

## 版本历史
- **v1.0.0**: 初始版本，支持初始化、环境分析、自动代码生成和数据驱动测试。
