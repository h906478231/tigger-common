---
name: ddd-ports-adapters
description: DDD端口适配器架构（六边形架构/洋葱架构/整洁架构）。依赖翻转原则、领域模块居中、可测试性、可重构性、对象转化。当设计系统架构或模块依赖关系时加载此skill。
---

# DDD 端口适配器架构

> 来源: https://ddd-fans.github.io/ddd-guideline/

## 定义
端口适配器模式，又叫六边形架构、洋葱架构、整洁架构。遵循依赖翻转原则（DIP），利用编程技巧将领域模块居于架构核心，让领域模块不依赖别的模块，别的模块来依赖领域模块。

## 何时采用
建议所有项目实现领域模型时都使用端口适配器。除非语言不支持接口/抽象类等抽象机制，否则都应使用。成本极小，收益很高。

## 为什么 DDD 要采用端口适配器

### 有利于实现纯粹干净的领域模型
领域模块中定义接口（端口），用领域语言表达。在领域模块外写适配器实现接口并使用具体技术（如 SQL）。通过依赖注入将适配器注入领域对象。既保持领域模块只有纯粹业务逻辑，又能与外部技术结合。

### 提升可测试性
领域对象最多只依赖接口/抽象类，这些依赖很容易被 mock，领域对象变得特别容易被测试。

### 提升可重构能力
领域模型代码不依赖外部，模块内重构更容易。只要保持事件、命令、端口语义正确，内部可任意重构。单元测试保证重构影响可见、可控、可验证。

### 有助于简化建模
领域对象可随时通过依赖翻转排除具体实现，大大降低对实现的担心，让建模者更专注于问题域和领域模型。

## 对象转化变多怎么办
就这么办。领域模型不使用外部对象，也不把领域对象暴露给外部，必然需要 DTO 和领域模型间的转化。对象职责应单一，不应一个对象同时承担前端格式、数据库结构、领域对象的责任。可通过技术手段降低转化成本（更富表达力的语言、代码生成框架等）。

## 领域模块不依赖外部的纯粹度
没必要纯粹到不能依赖日志框架。为了开发便利性，依赖诸如日志这样的基础框架是可以接受的。

## 与四层架构的关系
让基础设施层依赖领域层就成了端口适配器架构。做 DDD 时更关注领域模块，领域模块之外再分哪些层不那么重要。

---

## 代码落地模板（强制约束）
以下模板为通用的应用层实现规范。具体包名根据项目实际情况确定。
### 模块分层结构
```
{project}/
  {module}-domain/          ← 领域层（核心，不依赖外部）
    domain/
      {子域}/
        aggregate/          ← 聚合根
        command/            ← 命令定义 + 命令处理器（Handler 为 Command 内部静态类）
        event/              ← 领域事件
        model/              ← 值对象、枚举
        repository/          ← 仓储接口（端口）
        service/            ← 领域服务
      shared/               ← 共享基类（AggregateRoot、DomainEvent、Identifier等）
  {module}-application/     ← 应用层（编排、事务）
    application/
      {子域}/
        {子域}ApplicationService.java
  {module}-infrastructure/  ← 基础设施层（适配器）
    infrastructure/
      persistence/          ← 仓储实现、ORM 映射
      messaging/            ← 消息发布/监听实现
      external/             ← 外部服务适配器
  {module}-adapter/         ← 入口适配器（可选，也可放 infrastructure）
    adapter/
      web/                  ← Controller / REST API
      mq/                   ← MQ 消费者
      scheduler/            ← 定时任务
```
### 依赖方向（不可违反）
```
adapter / infrastructure / application  →  domain
                                          ↑
                                    不依赖任何外部模块
```
- domain 不依赖 application、infrastructure、adapter
- application 依赖 domain，不依赖 infrastructure
- infrastructure 依赖 domain（实现端口接口）
- adapter 依赖 application（调用应用服务）
### Application Service 模板
```java
package {basePackage}.application.{子域};
import {basePackage}.application.{子域}.req.{命令名}Req;
import {basePackage}.domain.{子域}.command.{命令名}Command;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/**
 * {子域中文名}应用服务
 */
@Service
@AllArgsConstructor
public class {子域}ApplicationService {
    private final {命令名}Command.Handler {命令名小写}CommandHandler;
    // 注入该子域所有的 Command.Handler
    /**
     * {用例描述}
     */
    @Transactional(rollbackFor = Exception.class)
    public {返回类型} {用例方法名}({命令名}Req req) {
        // 1. Req 转换为 Command
        {命令名}Command command = new {命令名}Command(
                req.getXxx(),
                req.getYyy()
        );
        // 2. 调用 CommandHandler
        return {命令名小写}CommandHandler.handle(command);
    }
    /**
     * 多命令编排示例：一个用例触发多个命令，在同一事务内
     */
    @Transactional(rollbackFor = Exception.class)
    public void {复合用例方法名}({复合用例}Req req) {
        CommandA commandA = new CommandA(req.getXxx());
        CommandB commandB = new CommandB(req.getYyy());
        commandAHandler.handle(commandA);
        commandBHandler.handle(commandB);
    }
}
```
### Application Service 强制规则
1. **一个子域一个 ApplicationService**：`{子域}ApplicationService`，不按聚合拆分
2. **职责只有四件事**：Req → Command 转换 + 事务管理 + 命令分发 + 结果转换
3. **事务在这里划分**：`@Transactional(rollbackFor = Exception.class)` 加在 ApplicationService 方法上
4. **不包含业务逻辑**：不写 if/else 业务判断，不操作聚合字段，只做 Req→Command 转换后调用 Command.Handler.handle()
5. **不直接依赖 Repository**：通过 CommandHandler 间接使用
6. **可编排多个命令**：一个用例可以在同一事务内调用多个 Command.Handler
7. **返回 DTO 而非领域对象**：如需返回数据给调用方，转换为 DTO，不暴露聚合
8. **入参为 Req 对象**：方法入参使用 `{命令名}Req`，在方法内部转换为 Command。Command 不暴露给应用层之外
9. **Req 类放在应用层**：`{basePackage}.application.{子域}.req` 包下，`@Getter @AllArgsConstructor` 或 `@Data`
### Controller → ApplicationService 交互模板
```java
package {basePackage}.adapter.web.{子域};
import {basePackage}.application.{子域}.{子域}ApplicationService;
import {basePackage}.application.{子域}.req.{命令名}Req;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
/**
 * {子域中文名} REST API
 */
@RestController
@RequestMapping("/api/{子域}")
@AllArgsConstructor
public class {子域}Controller {
    private final {子域}ApplicationService {子域小写}ApplicationService;
    @PostMapping("/{资源}")
    public ResponseEntity<?> {接口方法}(@RequestBody {命令名}Req req) {
        // 直接传递 Req 给应用服务，由应用服务负责转换为 Command
        var result = {子域小写}ApplicationService.{用例方法名}(req);
        return ResponseEntity.ok(result);
    }
}
```
### 完整调用链路（不可跳层）
```
Controller
  │  传递 Req，调用 ApplicationService
  ↓
ApplicationService
  │  Req → Command 转换，划分事务边界，调用 Command.Handler.handle(command)
  ↓
Command.Handler（领域层，Command 的内部静态类）
  │  加载聚合 → 调用聚合业务方法 → 保存聚合
  ↓
Aggregate（领域层）
  │  执行业务逻辑，注册领域事件
  ↓
Repository.save()（基础设施层实现）
  │  持久化聚合 + 发布领域事件
```
### 禁止事项
- ❌ Controller 直接调用 Command.Handler（必须经过 ApplicationService）
- ❌ Controller 直接调用 Repository（必须经过 ApplicationService）
- ❌ ApplicationService 直接操作聚合字段（必须经过 Command.Handler）
- ❌ ApplicationService 中写业务判断逻辑（业务逻辑在聚合内部）
- ❌ 用 `new` 创建 Command.Handler 实例（Handler 是 Spring Bean，必须通过构造器注入使用）
- ❌ 领域层依赖应用层或基础设施层（依赖方向反转）
- ❌ 把聚合对象直接返回给 Controller（必须转 DTO）
