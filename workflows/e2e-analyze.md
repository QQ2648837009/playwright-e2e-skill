---
description: 分析 Java Spring 项目的技术栈，生成项目技术档案和菜单清单
---

# 分析项目技术栈

## 前置条件

已完成 `/e2e-init` 初始化。

## 步骤

### 1. 分析构建配置

读取 `pom.xml` 或 `build.gradle`，记录：
- Spring Boot 版本
- 使用的模板引擎（Thymeleaf / JSP / FreeMarker）
- 是否包含 Spring Security
- 数据库类型

### 2. 分析 Controller 路由

扫描 `src/main/java/` 目录，找到所有 `@Controller` 类：
- 提取 `@RequestMapping`, `@GetMapping`, `@PostMapping` 注解
- 构建 URL → Controller → 方法映射
- 区分页面类型：展示页面 / 搜索表单 / 录入表单 / 编辑表单

### 3. 分析前端技术

检查以下位置：
- `src/main/resources/templates/` — Thymeleaf 模板
- `webapp/WEB-INF/jsp/` 或 `webapp/WEB-INF/views/` — JSP 页面
- `src/main/resources/static/` — 静态资源（JS/CSS）

提取：
- CSS 框架（Bootstrap / 原生等）
- JS 库（jQuery / Vue / React / 原生）
- 表单控件类型（标准 input / 日期选择器 / 富文本等）

### 4. 检测登录机制

检查是否存在：
- Spring Security 依赖（pom.xml 中 `spring-boot-starter-security`）
- Security 配置类（`WebSecurityConfigurerAdapter` / `SecurityFilterChain`）
- 登录页面模板

已在 `/e2e-init` 中配置过的不需要重复。

### 5. 生成 project_profile.md

在 `src/test/resources/e2e/project_profile.md` 生成：

```markdown
# 项目技术档案

## 基本信息
- 项目名: {项目名}
- Spring Boot 版本: x.x.x

## 后端技术
- 框架: Spring MVC
- 模板引擎: Thymeleaf / JSP
- 安全: Spring Security / 无

## 前端技术
- CSS 框架: Bootstrap x / 原生
- JS 库: jQuery / Vue / 原生
- 表单提交方式: 同步 POST / AJAX

## E2E 测试策略
- 元素定位: 优先 #id > [name] > CSS selector
- 等待策略: (SSR 页面自动等待 / SPA 需额外等待)
- 特殊控件: (日期选择器 → fill() / 下拉框 → selectOption())
```

### 6. 生成 menu_inventory.md

在 `src/test/resources/e2e/menu_inventory.md` 生成，列出几个主要示例菜单：

```markdown
# 菜单清单

| # | 菜单 | URL | 页面类型 | E2E 状态 |
|---|------|-----|---------|----------|
| 1 | (示例菜单1) | /xxx | 录入表单 | ⬜ 未创建 |
| 2 | (示例菜单2) | /yyy | 列表展示 | ⬜ 未创建 |
| 3 | (示例菜单3) | /zzz | 搜索表单 | ⬜ 未创建 |
| ... | (用户按需补充) | | | |
```

### 7. 向用户确认

将 `project_profile.md` 和 `menu_inventory.md` 展示给用户确认：
- 技术栈信息是否准确
- 菜单清单是否需要补充
- 是否有特殊的页面交互需要记录

## 完成标志

- [ ] `project_profile.md` 内容正确
- [ ] `menu_inventory.md` 包含至少 1 个待测菜单
- [ ] 用户确认无误
