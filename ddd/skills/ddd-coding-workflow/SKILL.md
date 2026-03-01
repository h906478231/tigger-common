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

**设计约束**：
1. `AggregateRoot<ID>`：
   - 泛型参数 `ID extends Identifier<?>`
   - 提供 `private final List<DomainEvent> domainEvents` 字段
   - 提供 `protected void registerEvent(DomainEvent event)` 方法
   - 提供 `public List<DomainEvent> getDomainEvents()` 返回不可变副本
   - 提供 `public void clearEvents()` 方法
2. `DomainEvent`：
   - 所有字段 `private final`（不可变）
   - 必须包含：`String eventId`（UUID）、`LocalDateTime occurredOn`、`String aggregateType`、`String aggregateId`
   - 构造函数接收 `aggregateType` 和 `aggregateId`，内部自动生成 `eventId` 和 `occurredOn`
3. `Identifier<T>`：
   - 泛型参数 `T` 为 ID 值类型
   - `private final T value` 字段
   - 构造函数对 `value` 进行非空校验
   - 重写 `equals()`、`hashCode()`、`toString()` 方法
4. `DomainException`：
   - 继承 `RuntimeException`
   - 包含 `private final String code` 字段
   - 构造函数接收 `code` 和 `message` 参数

**加载 skill**：`ddd-aggregate`（AggregateRoot 定义）、`ddd-domain-event`（DomainEvent 定义）

**验证**：编译通过。

---

### 阶段 2：生成值对象与枚举

**目标**：根据建模文档中聚合的"内部状态数据"，生成值对象和枚举类。

**输入来源**：建模文档 → 聚合设计 → 内部状态数据字段列表

**生成规则**：
1. 聚合 ID → 继承 `Identifier<T>` 的值对象类
**ID 生成策略指导**:
- **数据库序列**(推荐大部分场景):易实现、全局有序、空间小,适合关系型数据库场景
- **UUIDv7**(数据库不支持序列时推荐):简单、基本有序、无需额外基础设施,适合分布式场景
- **雪花算法**:极高性能、全局有序,需管理 worker node id,适合高并发写入场景
- 选择原则:优先数据库序列,无序列支持时用 UUIDv7,极高性能要求时用雪花算法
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
**查询方法命名与返回类型指导**:
- 按业务属性查询命名为 `findByXxx`（如 `findByUsername`、`findByTargetAndPurpose`）
- 返回单个聚合时：可能不存在用 `Optional<Aggregate>`，必定存在直接返回 `Aggregate`
- 查询方法参数可使用值对象类型（如 `Username`、`CodePurpose`），提升类型安全性
- 不在仓储接口定义分页查询、批量查询（属于 CQRS 读模型范畴）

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

**Policy 代码模板**：
```java
package {basePackage}.domain.{子域}.service;

import {basePackage}.domain.{子域}.command.{命令名}Command;
import {basePackage}.domain.{子域}.event.{事件名}Event;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.context.event.EventListener;

/**
 * {Policy 中文名}
 * Spring Bean，通过监听领域事件触发命令
 */
@Component
@AllArgsConstructor
public class {Policy名}Policy {

    private final {命令名}Command.Handler {命令名小写}CommandHandler;

    /**
     * 监听领域事件，触发相应命令
     *
     * @param event 领域事件
     */
    @EventListener
    public void handle{事件名去除Event后缀}({事件名}Event event) {
        // 1. 执行业务逻辑（可选），决定是否需要触发命令
        // ...

        // 2. 构造命令
        {命令名}Command command = new {命令名}Command(
                event.getXxx(),
                event.getYyy()
        );

        // 3. 执行命令
        {命令名小写}CommandHandler.handle(command);
    }
}
```

**Policy 约束**：
- 标注 `@Component`，由 Spring 管理为单例
- 通过构造器注入需要触发的 `Command.Handler`（禁止用 `new` 创建）
- 使用 `@EventListener` 监听领域事件
- 监听方法命名规则：`handle{事件名去除Event后缀}`，如 `OrderPaidEvent` → `handleOrderPaid()`
- Policy 内部决定是否触发命令以及构造命令参数
- 命令的实际执行由注入的 Handler 完成
**加载 skill**：`ddd-domain-service`

**包路径**：`{basePackage}.domain.{子域}.service`

**验证**：编译通过。

---

### 阶段 8：生成 Application Service

**目标**：为每个子域生成应用服务，作为外部调用领域层的入口。

**输入来源**：建模文档 → 领域命令清单（按子域分组）

**生成规则**：
1. 一个子域一个 ApplicationService
2. 注入该子域所有的 `{命令名}Command.Handler`（Spring Bean，通过构造器注入：`@AllArgsConstructor` + `private final` 字段）
3. 每个用例方法对应一个或多个命令的编排
4. `@Transactional(rollbackFor = Exception.class)` 加在方法上
5. 不包含业务逻辑，职责只有四件事：Req→Command 转换 + 事务管理 + 命令分发 + 结果转换
6. 入参为 `{命令名}Req` 对象，在方法内部转换为 Command。Command 不暴露给应用层之外
7. 为每个命令生成对应的 Req 类，放在 `{basePackage}.application.{子域}.req` 包下
8. Req 类是简单的数据载体（`@Getter @AllArgsConstructor` 或 `@Data`）
9. 返回 DTO 而非领域对象
10. 为每个用例方法定义返回 DTO 类，放在 `{basePackage}.application.common.dto` 包下
11. DTO 类是不可变的数据载体（`@Getter @AllArgsConstructor` + `private final` 字段）
12. 常见 DTO 类型：
    - `CommandResultDTO`：通用命令执行结果（success、message）
    - `{聚合名}IdDTO`：聚合 ID 返回对象（如 `UserIdDTO`）
    - `{业务对象}DTO`：业务数据返回对象（如 `VerificationTokenDTO`）
13. Req 与 DTO 的职责区分：
    - Req：入参对象，承载用户输入，放在 `{basePackage}.application.{子域}.req` 包
    - DTO：出参对象，承载返回数据，放在 `{basePackage}.application.common.dto` 包（跨子域共享）或 `{basePackage}.application.{子域}.dto` 包（子域专用）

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
- [ ] 所有 Policy 类遵循事件监听模板（监听事件 → 触发命令）
- [ ] 所有 ApplicationService 方法返回 DTO，未直接暴露领域对象
- [ ] 每个命令都有对应的 Req 类，Req 类放在正确的包路径下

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
