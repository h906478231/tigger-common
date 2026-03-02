# OpenSpec Plan & Execute

从 OpenSpec 规格自动生成执行计划并启动实施的工作流。

## 触发方式

```
/opsx-exec "feature-name"
```

## 工作流程

### 前置条件检查

1. 检查 `openspec/changes/{feature-name}/` 目录是否存在
   - 不存在 → 提示用户先运行 `/opsx:propose "{feature-name}"`
   - 存在 → 继续

### Phase 1: 读取 OpenSpec 规格

读取以下文件：
- `openspec/changes/{feature-name}/proposal.md`
- `openspec/changes/{feature-name}/specs/`（所有 spec 文件）
- `openspec/changes/{feature-name}/design.md`
- `openspec/changes/{feature-name}/tasks.md`

提取关键信息：
- 业务目标（从 proposal.md）
- 验收标准（从 specs/）
- 技术方案（从 design.md）
- 涉及的模块和文件（从 design.md）
- 任务清单（从 tasks.md）

### Phase 2: 生成 Prometheus Prompt

自动构建 Prometheus prompt：

```
@plan
基于 openspec/changes/{feature-name}/ 下的需求规格生成执行计划。

## 业务背景
[自动注入 proposal.md 的核心内容]

## 技术方案
[自动注入 design.md 的关键信息：
 - 涉及模块和文件
 - 关键 API 和数据流
 - 技术约束]

## 任务清单
[自动注入 tasks.md 的任务列表]

## 要求
- 生成带并行分组（Wave）的执行计划
- 包含依赖关系矩阵
- 为每个任务分配合适的 agent category
- 包含详细的 QA Scenarios
- 文件引用精确到行号
- 每个任务完成后，同步勾选 openspec/changes/{feature-name}/tasks.md 中对应的 checkbox
  （通过 load_skills=["openspec-apply-change"] 实现）
```

### Phase 3: 调用 Prometheus

执行上述 prompt，Prometheus 会：
1. 进行访谈（澄清技术细节）
2. 使用 explore agent 搜索代码库
3. 生成 `.sisyphus/plans/{feature-name}.md`

**等待 Prometheus 完成并输出计划摘要**

### Phase 4: 计划审查提示

输出计划摘要：

```
✓ 执行计划已生成：.sisyphus/plans/{feature-name}.md

计划概览：
- 任务数：X 个
- 并行波次：Y 个
- 预计耗时：Z
- 涉及文件：[列表]
- 关键依赖：[列表]

请审查计划文件，确认后输入 "execute" 开始执行，或输入 "abort" 取消
```

**等待用户输入**

### Phase 5: 启动 Atlas 执行

如果用户输入 "execute"：

```
/start-work
```

Atlas 自动接管执行。

### Phase 6: 自动验证（OpenSpec Verify）

Atlas 完成后，自动执行 OpenSpec 验证：

```
/opsx:verify
```

验证内容：
1. 对比代码实现和 spec 产物（proposal/specs/design/tasks）
2. 检查是否所有 tasks.md 中的任务都已完成
3. 验证实现是否满足 specs/ 中的验收标准
4. 检查是否有意图漂移（实现偏离需求）

### Phase 7: 输出最终报告

验证完成后，输出完整报告：

```
✓ 所有任务已完成

Atlas 执行结果：
- 编译：✅ 通过
- 类型检查：✅ 通过
- 测试：✅ 通过

OpenSpec 验证结果：
- tasks.md 完成度：✅ 100% (X/X)
- 验收标准满足度：✅ 100% (Y/Y)
- 意图对齐检查：✅ 通过
- 发现的问题：[列表或"无"]

修改文件清单：
- file1.ts
- file2.ts
...

下一步：
1. 如果验证通过 → /opsx:archive 归档变更
2. 如果发现问题 → 修复后重新验证
```

## 自动化程度

此 skill 实现了以下自动化：

✅ **自动化的部分**：
- 读取 OpenSpec 规格产物
- 生成 Prometheus prompt
- 启动 Atlas 执行
- 执行完成后自动运行 /opsx:verify
- 生成完整的验证报告

⚠️ **需要人工确认的部分**：
- OpenSpec 规格审查（在运行 /opsx-exec 之前）
- Prometheus 访谈问题回答
- 执行计划审查（输入 "execute" 确认）
- 验证报告审查（决定是否归档）

## 错误处理

## 注意事项

- 此 skill 不会跳过人工审查环节（OpenSpec 规格审查、执行计划审查）
- 如果需要完全自动化，请使用 AutoFlow agent（需要自定义配置）
- 建议在熟悉流程后再使用此 skill

## 示例

```
用户: /opsx-exec "user-auth"

AI: 
✓ 找到 OpenSpec 规格：openspec/changes/user-auth/

读取规格产物...
- proposal.md: 用户认证系统 - 支持邮箱注册、登录、JWT token 管理
- design.md: 使用 bcrypt 加密密码，JWT token 有效期 2h
- tasks.md: 4 个主要任务

生成 Prometheus prompt...

@plan
基于 openspec/changes/user-auth/ 生成执行计划。

业务目标：实现用户认证系统，支持邮箱注册、登录、JWT token 管理

技术方案：
- 使用 bcrypt 加密密码
- JWT token 有效期 2h
- 涉及模块：user-service、auth-middleware
...

[Prometheus 开始访谈]

Prometheus: 请确认密码加密的 salt rounds？
用户: 10

Prometheus: 需要实现 refresh token 吗？
用户: 本期不需要

[Prometheus 生成计划]

✓ 执行计划已生成：.sisyphus/plans/user-auth.md

计划概览：
- 任务数：8 个
- 并行波次：3 个
- 预计耗时：30-45 分钟
- 涉及文件：User.model.ts, auth.service.ts, auth.controller.ts, auth.middleware.ts

请审查计划文件，确认后输入 "execute" 开始执行

用户: execute

[启动 Atlas]

/start-work

[Atlas 执行中...]

✓ 所有任务已完成

[自动执行验证]

/opsx:verify

✓ OpenSpec 验证完成

Atlas 执行结果：
- 编译：✅ 通过
- 类型检查：✅ 通过

OpenSpec 验证结果：
- tasks.md 完成度：✅ 100% (4/4)
- 验收标准满足度：✅ 100% (8/8)
- 意图对齐检查：✅ 通过

修改文件清单：
- User.model.ts
- auth.service.ts
- auth.controller.ts
- auth.middleware.ts

下一步：
1. /opsx:archive — 归档变更
```
