---
description: 为首个菜单创建 E2E 测试（用户协作模式，迭代直到通过）
---

# 首个菜单测试（协作模式）

## 前置条件

已完成 `/e2e-analyze`，`project_profile.md` 和 `menu_inventory.md` 已生成。

## 目标

对 `menu_inventory.md` 中的一个菜单，通过用户协作完成 E2E 测试脚本的开发和验证。
建议优先选择 **录入表单类** 菜单（覆盖填充、提交、跳转、验证各环节）。

## 步骤

### 1. 用户选择目标菜单

提示用户从 `menu_inventory.md` 中选择一个菜单。

记录：
- 菜单名称
- 目标 URL
- 功能描述（录入/搜索/展示）

### 2. AI 分析页面结构

根据 `project_profile.md` 的技术栈信息：

1. **读取 Controller 代码**：
   - 找到对应的 `@Controller` 类和处理方法
   - 提取表单绑定的 Model 对象和字段

2. **读取模板文件**：
   - 分析 Thymeleaf/JSP 模板中的 HTML 结构
   - 提取表单 `<input>`, `<select>`, `<button>` 的 id/name 属性

3. **生成初版代码**（可能不够准确，后续修正）

### 3. 获取真实 DOM

向用户说明：

> 请在浏览器中执行以下步骤：
> 1. 启动应用（`mvn spring-boot:run` 或其他方式）
> 2. 打开浏览器，导航到目标页面 URL
> 3. 如需登录，先完成登录
> 4. 右键页面 → "检查" → 在 Elements 面板中
> 5. 右键 `<html>` 标签 → "Copy" → "Copy outerHTML"
> 6. 将复制的 HTML 粘贴给我

**AI 处理 HTML**：
- 解析真实 DOM 结构
- 验证/修正 Step 2 推断的 CSS Selectors
- 识别动态元素、弹窗、iframe 等特殊情况

### 4. 生成代码

基于真实 DOM 分析，生成 3 个文件：

1. **Page Object**: `src/test/java/e2e/pages/{menu}/{PageName}Page.java`
   - CSS Selectors 作为 `static final` 常量
   - 表单填充方法
   - 提交方法
   - 校验辅助方法

2. **Test Case**: `src/test/java/e2e/tests/{menu}/{PageName}E2ETest.java`
   - 页面加载测试
   - 数据驱动参数化测试
   - 表单验证测试

3. **Dataset**: `src/test/resources/e2e/data/{menu}/{page_name}_valid.json`
   - 正常场景数据

### 5. 用户运行测试

提示用户运行：

```bash
# 确保应用正在运行
mvn test -Pe2e -Dtest=e2e.tests.{menu}.{PageName}E2ETest -v
```

### 6. 分析结果 & 修正

**如果通过** ✅：
- 恭喜！记录成功经验，进入 Step 7

**如果失败** ❌：
- 请用户提供错误日志
- 常见问题排查：
  - **Selector 找不到**：DOM 结构与模板不同（运行时 JS 修改了 DOM）
  - **超时**：页面加载过慢，需增加等待
  - **URL 断言失败**：重定向路径与预期不同
  - **登录态丢失**：auth.json 未正确保存或已过期
- 修正代码后，让用户再次运行 → 循环直到通过

### 7. 完成 & 记录

测试通过后：
1. 更新 `menu_inventory.md` 中该菜单状态为 ✅
2. **记录关键经验**，用于后续生成 `create_scripts_workflow.md`：
   - 实际使用的 Selector 策略
   - 遇到的坑和解决方案
   - 页面特有的等待策略
   - 特殊控件的处理方式

## 完成标志

- [ ] Page Object 已创建
- [ ] Test Case 已创建
- [ ] Dataset 已创建
- [ ] `mvn test -Pe2e -Dtest={PageName}E2ETest` 全部通过
- [ ] `menu_inventory.md` 已更新
- [ ] 经验已记录（供 Step 5 生成 workflow）

## 下一步

测试通过后，执行自动生成 `create_scripts_workflow.md`：
基于以上经验总结项目特定的标准化脚本创建流程。
