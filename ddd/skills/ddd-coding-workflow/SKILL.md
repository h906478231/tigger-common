---
name: ddd-coding-workflow
description: DDD代码落地的阶段化流程。根据建模文档（domain-model.md）按固定阶段生成领域层和应用层代码。当需要将DDD建模结果转化为代码时加载此skill。
---

# DDD 代码落地工作流

## 前置条件

1. `docs/ddd/domain-model.md` 已存在且包含完整建模结果
2. 项目中已有 shared 基类（AggregateRoot、DomainEvent、Identifier、DomainException），如果没有则在阶段 1 创建

## 输入

建模文档 `docs/ddd/domain-model.md`，包含：
- 领域事件清单（含类名）
- 领域命令清单（含类名、前置条件）
- Policy 清单（含类名）
- 聚合设计（含聚合根、ID、状态数据、不变量、领域服务）
- 聚合间关系

## 执行流程（不可跳步）

```
阶段 1：生成 shared 基类 → 验证 →
阶段 2：生成值对象与枚举 → 验证 →
阶段 3：生成领域事件 → 验证 →
阶段 4：生成领域命令（含 CommandHandler 内部静态类） → 验证 →
阶段 5：生成聚合根 → 验证 →
阶段 6：生成仓储接口 → 验证 →
阶段 7：生成领域服务 → 验证 →
阶段 8：生成 Application Service → 验证 →
阶段 9：整体编译验证
```

---

### 阶段 1：生成 shared 基类

**目标**：确保领域层的基础设施类存在。

**检查是否已存在**：
- `AggregateRoot<ID>` — 聚合根基类，提供 domainEvents 管理
- `DomainEvent` — 领域事件基类，含 eventId、occurredOn、aggregateType、aggregateId
- `Identifier<T>` — 聚合 ID 基类
- `DomainException` — 领域异常基类

**如果已存在**：跳过，直接进入阶段 2。
**如果不存在**：按照项目代码风格创建。

**加载 skill**：`ddd-aggregate`（AggregateRoot 定义）、`ddd-domain-event`（DomainEvent 定义）

**验证**：编译通过。

---

### 阶段 2：生成值对象与枚举

**目标**：根据建模文档中聚合的"内部状态数据"，生成值对象和枚举类。

**输入来源**：建模文档 → 聚合设计 → 内部状态数据字段列表

**生成规则**：
1. 聚合 ID → 继承 `Identifier<T>` 的值对象类
2. 状态枚举（如订单状态）→ 枚举类
3. 复合字段（如地址、金额）→ 值对象类
4. 简单字段（如 String、int）→ 不生成，直接在聚合中使用

**加载 skill**：`ddd-value-object`

**包路径**：`{basePackage}.domain.{子域}.model`

**验证**：编译通过。

---

### 阶段 3：生成领域事件

**目标**：根据建模文档的事件清单，生成领域事件类。

**输入来源**：建模文档 → 领域事件清单

**生成规则**：
1. 每个事件一个类，继承 `DomainEvent`
2. 类名必须以 `Event` 结尾
3. 事件是不可变的：所有字段 `private final`，`@Getter`，无 setter
4. 构造函数调用 `super(aggregateType, aggregateId)` 并初始化所有字段
5. 事件携带足够的业务信息（减少消费方回查聚合）

**加载 skill**：`ddd-domain-event`

**包路径**：`{basePackage}.domain.{子域}.event`

**验证**：编译通过。

---

### 阶段 4：生成领域命令（含 CommandHandler）

**目标**：根据建模文档的命令清单，生成命令类及其内部的 CommandHandler 静态类。

**输入来源**：建模文档 → 领域命令清单 + 聚合设计

**生成规则**：
1. 每个命令一个 `final class`，类名必须以 `Command` 结尾
2. 命令是不可变值对象：所有字段 `private final`，`@Getter @AllArgsConstructor`
3. 命令不包含业务逻辑，只是数据载体
4. 命令参数来自建模文档的"输入数据"列
5. 每个 Command 内部定义一个 `public static class Handler`，作为该命令的处理器
6. Handler 只有一个 public 方法 `handle(XxxCommand command)`
7. Handler 依赖通过构造器注入（`@AllArgsConstructor` + `private final` 字段）
8. Handler 不包含事务注解（事务在应用层）
9. 创建型命令 Handler：前置校验 → 聚合工厂创建 → 保存
10. 操作型命令 Handler：加载聚合 → 空值检查 → 调用业务方法 → 保存
11. 业务逻辑在聚合内部，Handler 只做编排

**加载 skill**：`ddd-domain-command`（Command + Handler 模板和强制规则）

**包路径**：`{basePackage}.domain.{子域}.command`

**验证**：编译通过。

---

### 阶段 5：生成聚合根

**目标**：根据建模文档的聚合设计，生成聚合根类。

**输入来源**：建模文档 → 聚合设计（聚合根、ID、承担的命令、产生的事件、内部状态数据、不变量）

**生成规则**：
1. 继承 `AggregateRoot<{聚合ID类型}>`
2. 内部状态字段来自建模文档的"内部状态数据"
3. 创建型命令 → 静态工厂方法 `create(...)`，内部调用 `registerEvent()`
4. 操作型命令 → 实例方法，内部执行业务逻辑 + `registerEvent()`
5. 不变量 → 在业务方法中用 guard clause 强制保证
6. 私有构造函数，防止外部直接 new
7. `@Getter` 暴露只读状态，无 public setter

**加载 skill**：`ddd-aggregate`

**包路径**：`{basePackage}.domain.{子域}.aggregate`

**验证**：编译通过。

---

### 阶段 6：生成仓储接口

**目标**：为每个聚合生成仓储接口（端口）。

**输入来源**：建模文档 → 聚合设计

**生成规则**：
1. 接口定义在领域层，实现在基础设施层
2. 必须包含 `save(Aggregate)` 和 `findById(AggregateId)`
3. 根据业务需要添加其他查询方法（如 `findByUsername`）
4. 仓储遵循整存整取原则

**加载 skill**：`ddd-domain-service`（仓储定义）

**包路径**：`{basePackage}.domain.{子域}.repository`

**验证**：编译通过。

---

### 阶段 7：生成领域服务

**目标**：根据建模文档中聚合关联的领域服务，生成领域服务接口或类。

**输入来源**：建模文档 → 聚合设计 → 领域服务字段

**生成规则**：
1. 需要外部实现的（如唯一性检查）→ 定义为接口（端口），实现在基础设施层
2. 纯领域逻辑的 → 直接实现为类
3. 领域服务是无状态的
4. Policy → 根据建模文档的 Policy 清单生成，监听事件触发命令

**加载 skill**：`ddd-domain-service`

**包路径**：`{basePackage}.domain.{子域}.service`

**验证**：编译通过。

---

### 阶段 8：生成 Application Service

**目标**：为每个子域生成应用服务，作为外部调用领域层的入口。

**输入来源**：建模文档 → 领域命令清单（按子域分组）

**生成规则**：
1. 一个子域一个 ApplicationService
2. 注入该子域所有的 `{命令名}Command.Handler`（Spring Bean，通过 `@Autowired` 注入）
3. 每个用例方法对应一个或多个命令的编排
4. `@Transactional(rollbackFor = Exception.class)` 加在方法上
5. 不包含业务逻辑，职责只有四件事：Req→Command 转换 + 事务管理 + 命令分发 + 结果转换
6. 入参为 `{命令名}Req` 对象，在方法内部转换为 Command。Command 不暴露给应用层之外
7. 为每个命令生成对应的 Req 类，放在 `{basePackage}.application.{子域}.req` 包下
8. Req 类是简单的数据载体（`@Getter @AllArgsConstructor` 或 `@Data`）
9. 返回 DTO 而非领域对象

**加载 skill**：`ddd-ports-adapters`（Application Service 模板和强制规则）

**包路径**：`{basePackage}.application.{子域}`

**验证**：编译通过。

---

### 阶段 9：整体编译验证

**目标**：确保所有生成的代码可以编译通过。

**执行步骤**：
1. 对所有变更文件执行 `lsp_diagnostics`，确认无编译错误
2. 如果项目有构建命令，执行编译验证
3. 检查依赖方向：领域层不依赖应用层或基础设施层

**验证通过标准**：
- [ ] 所有文件编译无错误
- [ ] 领域层无外部依赖（除基础框架如 lombok、slf4j）
- [ ] 每个 Command 内部都有对应的 Handler 静态类
- [ ] 每个聚合都有对应的 Repository 接口
- [ ] ApplicationService 覆盖了所有命令

---

## 关键约束（贯穿全流程）

1. **不可跳步**：必须按 1→2→3→4→5→6→7→8→9 顺序执行
2. **每阶段必须验证**：生成代码后立即验证编译，不通过则修复后再进入下一阶段
3. **严格遵循建模文档**：类名、字段、关系必须与 `domain-model.md` 一致
4. **加载对应 skill**：每个阶段必须加载指定的 skill，遵循其中的强制规则和代码模板
5. **依赖方向不可违反**：domain ← application ← adapter/infrastructure
6. **不生成基础设施层代码**：本流程只生成领域层和应用层，基础设施层（Repository 实现、MQ 适配器等）单独处理
7. **匹配项目现有风格**：如果项目中已有 DDD 代码，新生成的代码必须与现有风格一致

## 增量生成规则

当建模文档更新后重新执行代码落地时：
- 只生成新增或变更的部分，不重新生成未变更的代码
- 新增的类正常创建
- 变更的类用 edit 工具增量修改
- 删除的建模对象对应的代码需要手动确认后删除
