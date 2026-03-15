---
description: 初始化 E2E 测试环境（创建目录结构 + 配置 Maven + 生成基础类）
---

# 初始化 E2E 测试环境

执行此 workflow 前，请先阅读 `.agent/skills/playwright-e2e-test/SKILL.md` 了解框架规范。

## 步骤

### 1. 确认项目基本信息

向用户确认：
- **项目根目录**：确定 `pom.xml` 所在位置
- **BASE_URL**：应用运行地址（默认 `http://localhost:8080`）
- **是否需要登录**：系统是否有登录页面
  - 如果需要，收集：登录 URL、测试账号/密码

### 2. 创建目录结构

在项目的 `src/test/` 下创建以下目录：

```bash
mkdir -p src/test/java/e2e/base
mkdir -p src/test/java/e2e/pages/login
mkdir -p src/test/java/e2e/tests
mkdir -p src/test/resources/e2e/auth
mkdir -p src/test/resources/e2e/data
mkdir -p src/test/resources/e2e/reports
```

// turbo

### 3. 生成基础类

从 Skill 模板复制并生成：
- `src/test/java/e2e/base/BaseE2ETest.java` — 从 `templates/BaseE2ETest.java.tpl`
- `src/test/java/e2e/base/BasePage.java` — 从 `templates/BasePage.java.tpl`
- `src/test/java/e2e/pages/login/LoginPage.java` — 从 `templates/LoginPage.java.tpl`

根据用户提供的信息，修改 `LoginPage.java` 中的选择器以匹配实际登录页面。

### 4. 生成配置文件

创建 `src/test/resources/e2e/e2e-config.properties`：

```properties
# E2E Test Configuration
e2e.base-url=http://localhost:8080
e2e.headless=true

# Login Configuration
e2e.login.required=false
e2e.login.url=/login
e2e.login.username=admin
e2e.login.password=admin123
e2e.login.username-selector=#username
e2e.login.password-selector=#password
e2e.login.submit-selector=button[type='submit']
```

根据用户确认的信息修改 `e2e.login.required` 和相关登录配置。

### 5. 配置 Maven pom.xml

参考 `templates/pom-profile.xml.tpl`，在项目 `pom.xml` 中进行两处修改：

1.  **主 Build 配置**：在 `<build><plugins>` 中添加 `maven-compiler-plugin` 排除 `e2e/**`。这是为了确保在不激活 `e2e` profile 时（即普通运行项目时），编译器不会因为找不到 Playwright 依赖而报错。
2.  **Profiles 配置**：添加 `e2e` profile，包含：
    - Playwright, AssertJ, Jackson 依赖。
    - `maven-compiler-plugin` 配置以 **撤销** 排除（`<testExclude>none</testExclude>`）。
    - `maven-surefire-plugin` 配置以仅包含 `e2e/**/*E2ETest.java`。

**注意**：务必确认主 build 中的排除配置已生效。

### 6. 安装 Playwright 浏览器

```bash
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium" -Pe2e
```

### 7. 创建 .gitignore 条目

在 `.gitignore` 中添加：
```
src/test/resources/e2e/auth/auth.json
src/test/resources/e2e/reports/
```

### 8. 验证

```bash
mvn compile -Pe2e
```

编译通过即表示初始化成功。

## 完成标志

- [ ] 目录结构已创建
- [ ] BaseE2ETest.java + BasePage.java + LoginPage.java 已生成
- [ ] e2e-config.properties 已配置
- [ ] pom.xml e2e profile 已添加
- [ ] `mvn compile -Pe2e` 编译通过
