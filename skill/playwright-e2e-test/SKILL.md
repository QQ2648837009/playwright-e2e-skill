---
name: playwright-e2e-test
description: Java Spring B/S 项目的 Playwright E2E 自动化测试框架。提供标准化的目录结构、代码模板和工作流，帮助 AI 为指定菜单生成 E2E 测试代码。
---

# Playwright E2E 测试框架 Skill

## 概述

本 Skill 为 Java Spring B/S 架构项目提供 E2E（端到端）网页自动化测试能力。使用 **Playwright for Java + JUnit 5 + Maven**，通过 Page Object Model 模式，为系统的每个菜单/页面生成自动化测试脚本。

有关快速上手指南和详细使用步骤，请参考 [README.md](./README.md)。

> **与 Controller 单元测试的区别**：Controller 测试用 MockMvc 模拟 HTTP，不打开浏览器；E2E 测试打开真实浏览器，模拟用户的完整操作流程。

## 技术栈

| 组件 | 选型 |
|------|------|
| 语言 | Java 17+ |
| 构建 | Maven（pom.xml 统一管理） |
| 测试框架 | JUnit 5 |
| 浏览器自动化 | Playwright for Java (`com.microsoft.playwright`) |
| 设计模式 | Page Object Model (POM) |
| 数据驱动 | JSON (Jackson) |
| 断言 | AssertJ |

## 目录结构规范

E2E 测试代码放在 `src/test/java/e2e/` 下，与现有 Controller 单元测试完全分离。

```
src/test/
├── java/
│   ├── {项目原有包}/                  # Controller 单元测试（不动）
│   │
│   └── e2e/                          # E2E 测试
│       ├── base/
│       │   ├── BaseE2ETest.java       # Playwright 生命周期 + 登录 session
│       │   └── BasePage.java          # 通用页面操作封装
│       ├── pages/
│       │   ├── login/
│       │   │   └── LoginPage.java     # 登录页 Page Object
│       │   └── {菜单名}/
│       │       └── {页面名}Page.java  # 每个页面一个 PO
│       └── tests/
│           └── {菜单名}/
│               └── {页面名}E2ETest.java
│
└── resources/e2e/
    ├── auth/                          # 登录 session（运行时生成）
    │   └── .gitkeep
    ├── e2e-config.properties          # BASE_URL + 登录配置
    ├── project_profile.md             # 项目技术档案
    ├── menu_inventory.md              # 菜单清单（用户维护）
    ├── data/                          # 测试数据集
    │   └── {菜单名}/
    │       ├── {页面名}_valid.json
    │       ├── {页面名}_required.json
    │       └── {页面名}_boundary.json
    └── reports/                       # 测试报告（运行时生成）
        └── run_{timestamp}/
            ├── report.html
            ├── result.json
            └── screenshots/
```

## Page Object 编码规范

### 1. 粒度
- **一个页面 = 一个 Page Object**
- 按菜单分包（directory）
- 每个 PO 只关注一个 URL 对应的页面

### 2. Selector 优先级
```
#id > [name=xxx] > [data-testid=xxx] > CSS selector > XPath
```
- 优先使用稳定的 `id` 和 `name` 属性
- 避免依赖动态生成的 class 名或层级结构过深的选择器

### 3. 等待策略
- Playwright 内置自动等待，通常不需要显式 `Thread.sleep()`
- 页面跳转后使用 `page.waitForURL()` 确认导航完成
- AJAX 请求后使用 `page.waitForResponse()` 或 `locator.waitFor()`

### 4. CSS Selector 定义方式
所有 Selector 集中定义为类的 `static final` 常量：
```java
public class CreateOwnerPage extends BasePage {
    private static final String FIRST_NAME = "#firstName";
    private static final String LAST_NAME = "#lastName";
    private static final String SUBMIT_BTN = "button[type='submit']";
    // ...
}
```

### 5. 方法命名
| 操作类型 | 命名模式 | 示例 |
|---------|---------|------|
| 导航 | `navigateTo{Page}()` | `navigateToCreateOwner()` |
| 填充表单 | `fill{Form}(params)` | `fillOwnerForm(data)` |
| 提交 | `submit{Form}()` | `submitOwnerForm()` |
| 获取文本 | `get{Element}Text()` | `getOwnerNameText()` |
| 断言辅助 | `is{State}()` | `isFormValid()` |

## 数据驱动测试规范

### 数据集命名
`{页面名}_{场景}.json`

### 数据集格式
```json
{
  "name": "场景描述",
  "test_data": {
    "field1": "value1",
    "field2": "value2"
  },
  "expected": {
    "success": true,
    "url_contains": "/expected/path",
    "page_contains": "预期页面文本"
  }
}
```

### JUnit 5 参数化测试
使用 `@ParameterizedTest` + `@MethodSource` 加载多个数据集：
```java
@ParameterizedTest(name = "{0}")
@MethodSource("loadDatasets")
void testCreateOwner(String name, Map<String, String> data, Map<String, Object> expected) {
    // 使用 data 填充表单，使用 expected 做断言
}
```

## 登录 Session 管理

框架使用 Playwright 的 `storageState` 机制：
1. `@BeforeAll` 中检查是否已有 `auth.json`
2. 没有 → 调用 `LoginPage.login()` → 保存 cookies 到 `auth.json`
3. `@BeforeEach` 中用 `auth.json` 创建浏览器上下文 → 自动携带登录态
4. 无需登录的系统设置 `e2e.login.required=false`

## 运行方式

```bash
# 运行所有 E2E 测试
mvn test -Pe2e

# 运行单个测试
mvn test -Pe2e -Dtest=e2e.tests.owner.CreateOwnerE2ETest

# 运行某个菜单的所有测试
mvn test -Pe2e -Dtest="e2e.tests.owner.*"
```

## 模板文件

本 Skill 的 `templates/` 目录包含以下代码模板，初始化时使用：

| 模板 | 用途 |
|------|------|
| `BaseE2ETest.java.tpl` | Playwright 生命周期 + 登录管理 |
| `BasePage.java.tpl` | 通用页面操作封装 |
| `LoginPage.java.tpl` | 登录页 Page Object |
| `PageObject.java.tpl` | Page Object 骨架 |
| `E2ETestCase.java.tpl` | 测试用例骨架 |
| `dataset.json.tpl` | 数据集骨架 |
| `pom-profile.xml.tpl` | Maven e2e Profile 配置 |

## 示例文件

`examples/` 目录包含来自 Spring PetClinic 项目的真实案例：

| 示例 | 说明 |
|------|------|
| `CreateOwnerPage.java` | 录入表单类 Page Object 案例 |
| `CreateOwnerE2ETest.java` | 数据驱动测试用例案例 |
| `EditOwnerE2ETest.java` | 编辑表单类案例 (处理动态 ID) |
| `AddPetE2ETest.java` | 关联对象创建案例 (下拉框/日期选择) |
| `create_owner_valid.json` | 基础数据集案例 |
| `find_owners_scenarios.json` | 多场景数据集案例 |

## 使用流程

请参考以下 workflow 文件，按顺序执行：

1. `/e2e-init` — 初始化 E2E 环境
2. `/e2e-analyze` — 分析项目技术栈
3. `/e2e-first-test` — 首个菜单协作测试
4. 自动生成 `create_scripts_workflow.md` — 后续菜单的标准流程
5. `/e2e-run` — 运行与验证
