---
name: ddd-domain-command
description: DDD领域命令的建模与实现。聚焦命令定义、目标聚合、专用命令处理器实现类、泛型父接口 `CommandHandler<C, R>`、命令实现与事务边界，不负责应用服务编排。
---

# DDD 领域命令

> 参考: https://ddd-fans.github.io/ddd-guideline/

## 输入
- `docs/ddd/domain-model.md` 提供命令、目标聚合、命令参数、返回模型、领域规则。
- `docs/ddd/application-model.md` 提供应用服务如何调用命令处理器实现类。
- 本 skill 只负责领域命令侧建模与实现，不负责 Req/DTO/Application Service。

## 职责边界
- 负责: 命令对象、命令处理器实现类、聚合调用、领域校验、持久化。
- 不负责: Controller、Req/DTO、Application Service 编排、事务注解放置策略。
- 事务边界默认由应用层控制，命令处理器只表达领域语义。

## 核心规则

### 1. 命令是明确的领域意图
- 一个命令只表达一个明确业务动作。
- 命令参数优先使用值对象、枚举、聚合 ID，而不是裸 `String` / `Long`。
- 命令对象保持不可变，推荐 `final class` + 全参构造。

### 2. 公开入口使用专用命令处理器实现类
- 保留一个通用泛型父接口 `CommandHandler<C, R>`，仅用于约束输入/输出签名。
- 对应用层与 Policy 暴露的稳定入口，使用专用命令处理器实现类 `XxxCommandHandler`。
- 应用层直接注入 `RegisterAccountCommandHandler` 这类专用实现类，而不是直接注入 `CommandHandler<C, R>`。
- 当前默认规则下，不额外生成 `Adapter` 类。
- `XxxCommandHandler` 自身直接承载命令处理逻辑。

推荐公开入口:

```java
package {domainBasePackage}.api;

public interface CommandHandler<C, R> {

    R handle(C command);
}
```

```java
package {domainBasePackage}.api;

import {domainBasePackage}.command.RegisterAccountCommand;
import {domainBasePackage}.model.UserId;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class RegisterAccountCommandHandler implements CommandHandler<RegisterAccountCommand, UserId> {

    @Override
    public UserId handle(RegisterAccountCommand command) {
        // ...
    }
}
```

### 3. 命令处理器只做领域动作
- 从仓储加载聚合。
- 调用聚合行为或领域服务。
- 保存聚合。
- 返回领域结果对象、聚合 ID 或 `Void`。
- 不处理 HTTP、JSON、Req/DTO 等适配器问题。

### 4. 返回值约定
- 有业务结果时，返回明确领域结果类型。
- 无业务结果时，统一使用 `Void`，约定 `handle(...)` 返回 `null`。

## 推荐包结构

### 独立领域模块
```text
{domainModule}/
  src/main/java/
    {domainBasePackage}/
      api/               <- CommandHandler<C, R> 与 XxxCommandHandler
      aggregate/
      command/
      event/
      model/
      repository/
      port/
      service/
      shared/
```

### 单模块但独立领域包
```text
{basePackage}.ddddomain.api
{basePackage}.ddddomain.aggregate
{basePackage}.ddddomain.command
{basePackage}.ddddomain.event
{basePackage}.ddddomain.model
{basePackage}.ddddomain.repository
{basePackage}.ddddomain.port
{basePackage}.ddddomain.service
```

## 模板

### 模板：泛型父接口
```java
package {domainBasePackage}.api;

public interface CommandHandler<C, R> {

    R handle(C command);
}
```

### 模板：命令对象
```java
package {domainBasePackage}.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class RegisterAccountCommand {

    private final Username username;
    private final PlainPassword plainPassword;
    private final Email email;
    private final Phone phone;
    private final VerificationToken verificationToken;
}
```

### 模板：专用公开入口实现类
```java
package {domainBasePackage}.api;

import {domainBasePackage}.aggregate.UserAccount;
import {domainBasePackage}.command.RegisterAccountCommand;
import {domainBasePackage}.model.UserId;
import {domainBasePackage}.repository.UserAccountRepository;
import {domainBasePackage}.service.UsernameUniquenessChecker;
import {domainBasePackage}.service.VerificationTokenVerifier;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class RegisterAccountCommandHandler implements CommandHandler<RegisterAccountCommand, UserId> {

    private final UserAccountRepository userAccountRepository;
    private final UsernameUniquenessChecker usernameUniquenessChecker;
    private final VerificationTokenVerifier verificationTokenVerifier;

    @Override
    public UserId handle(RegisterAccountCommand command) {
        usernameUniquenessChecker.check(command.getUsername());
        verificationTokenVerifier.verify(command.getVerificationToken());

        UserAccount account = UserAccount.create(
                UserId.generate(),
                command.getUsername(),
                command.getPlainPassword(),
                command.getEmail(),
                command.getPhone()
        );

        userAccountRepository.save(account);
        return account.getId();
    }
}
```

### 模板：无返回值命令公开入口实现类
```java
package {domainBasePackage}.api;

import {domainBasePackage}.aggregate.UserAccount;
import {domainBasePackage}.command.DisableAccountCommand;
import {domainBasePackage}.repository.UserAccountRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class DisableAccountCommandHandler implements CommandHandler<DisableAccountCommand, Void> {

    private final UserAccountRepository userAccountRepository;

    @Override
    public Void handle(DisableAccountCommand command) {
        UserAccount account = userAccountRepository.findById(command.getTargetUserId());
        account.disable(command.getOperatorId(), command.getReason());
        userAccountRepository.save(account);
        return null;
    }
}
```

## 检查清单
- [ ] 命令都来自 `domain-model.md`，没有偷做应用层建模。
- [ ] 命令参数优先使用值对象、枚举、聚合 ID。
- [ ] 每个命令都有对应的 `XxxCommandHandler implements CommandHandler<C, R>`。
- [ ] 应用层与 Policy 依赖 `api` 中的 `XxxCommandHandler`，不直接注入泛型接口。
- [ ] 无返回值命令统一返回 `Void`。
- [ ] 命令处理器中完成加载聚合、调用行为、保存聚合。

## 反模式
- 不要把命令处理器写成 Application Service、Controller 或 DTO 转换器。
- 不要让应用层绕过 `api` 直接依赖 `command` 包内实现细节。
- 不要在命令处理器中混入 HTTP / JSON / MQ 等适配器细节。
- 不要为了公开入口再额外生成 `Adapter` 类。
- 不要让命令处理器反推应用层编排。