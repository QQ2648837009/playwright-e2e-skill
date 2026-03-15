---
description: 运行 E2E 测试并验证结果（查看报告和截图）
---

# 运行与验证

## 运行测试

### 运行所有 E2E 测试

```bash
mvn test -Pe2e
```

### 运行指定菜单的测试

```bash
# 运行 owner 菜单的所有测试
mvn test -Pe2e -Dtest="e2e.tests.owner.*"

# 运行单个测试类
mvn test -Pe2e -Dtest=e2e.tests.owner.CreateOwnerE2ETest
```

### 指定浏览器模式

```bash
# 有头模式（调试时用）
mvn test -Pe2e -De2e.headless=false

# 无头模式（CI/默认）
mvn test -Pe2e -De2e.headless=true
```

### 指定 Base URL

```bash
mvn test -Pe2e -De2e.base-url=https://your-server:8080
```

## 查看报告

测试完成后，报告保存在 `src/test/resources/e2e/reports/run_{timestamp}/` 下：

```
reports/run_20260314_211132/
├── report.html          # HTML 可视化报告（浏览器打开）
├── result.json          # JSON 结构化结果
└── screenshots/         # 截图
    ├── pageLoads.png
    ├── testCreateOwner_正常创建主人.png
    └── formValidationEmpty.png
```

### 查看截图

```bash
# macOS
open src/test/resources/e2e/reports/run_*/screenshots/
```

### 查看 HTML 报告

```bash
open src/test/resources/e2e/reports/run_*/report.html
```

## 常见问题

### 1. 测试超时
- 检查应用是否正在运行
- 检查 `e2e-config.properties` 中的 `e2e.base-url` 是否正确
- 增加 Playwright 超时：`page.setDefaultTimeout(30000)`

### 2. 登录失败
- 删除 `src/test/resources/e2e/auth/auth.json` 强制重新登录
- 检查 `e2e-config.properties` 中的登录配置
- 检查 `LoginPage.java` 中的 Selector 是否匹配实际页面

### 3. Selector 定位失败
- 用浏览器开发者工具确认元素的 CSS Selector
- 检查是否有 iframe 或 shadow DOM
- 检查元素是否需要滚动到可视区域

### 4. 清理测试数据
- E2E 测试会向真实数据库写入数据
- 建议使用独立的测试数据库
- 或在测试中使用带时间戳的唯一数据，避免冲突
