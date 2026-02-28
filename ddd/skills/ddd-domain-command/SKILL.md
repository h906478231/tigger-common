---
name: ddd-domain-command
description: DDD领域命令的建模与实现。命令定义、命名规则（祈使句）、与事件和聚合关系、CommandHandler、批量处理、原子性、事务边界。当设计或实现领域命令时加载此skill。
---

# DDD 领域命令

> 来源: https://ddd-fans.github.io/ddd-guideline/

## 一、建模篇

### 定义
领域命令是外部发给领域模块的指令，期望领域模块为用户完成一件有价值的事情。领域命令是外部主动触发领域模型执行功能的唯一办法。

### 是否必须
- 事件风暴建模：必须
- 其它建模方法：不一定，但建议建模出领域命令，显式表达领域模型能提供什么功能

### 命令 ≠ HTTP 接口
领域模型是抽象的，系统对外接口是实现层面的。一个接口可能触发多个命令，一个命令可能被多个接口触发，某个接口可能不触发任何命令。应先从问题域出发建模命令，实现时再考虑接口。

### 命令 ≠ 用例
用例侧重外部和系统的交互，一个用例可能触发多个命令，也可能不触发命令（纯查询）。命令粒度比用例更细。

### 命令与事件的关系
- 命令执行成功总是会发布领域事件
- 命令执行失败时也可以发布领域事件（如"xxx已失败"），但不需要对所有命令都建失败事件

### 命令与聚合的关系
- 命令总是被一个或多个聚合执行
- 多个聚合参与一个命令是自然的：有的提供查询/判断，有的发生状态变更

---

## 二、实现篇

### 是否需要实现
只要建模出了领域命令就应该实现，这是 DDD 核心方法论，与是否使用 CQRS 无关。

### CommandHandler
- 领域模块内始终有一个对象扮演 CommandHandler 角色，负责接收命令并决定执行哪些业务功能
- CommandHandler 不是应用服务。领域对象间的协作逻辑也是领域逻辑，不应泄露到领域模块外
- 某些 DDD 框架可能帮你完成了 CommandHandler 职责

### 命令间调用
命令执行过程中可以调用另一个命令，重用已有命令实现子功能。

### 操作范围
- 一个命令可以操作多个聚合
- 一个命令执行过程中可以发出多个领域事件

### 批量处理
- 如果批量中各处理完全孤立 → 不需要单独建命令，在领域模块外循环调用
- 如果处理间存在业务约束 → 单独建命令在领域模块内实现
- 性能不够时：预读缓存、异步处理、甚至放弃领域模型直接操作数据库

### 返回值
领域命令本身是值对象，不存在返回值。但命令执行可以有结果（如返回新建订单 id）。

### 同步 vs 异步
根据具体技术实现和场景选择，正确实现功能即可。

### 原子性
- 命令不可成功一半，要么成功要么失败，执行结果强一致
- 一般将一个命令放在一个数据库事务内执行
- 可以在一个数据库事务内执行多个命令

### 事务边界
在领域模块之外划分。

---

## 三、代码落地模板（强制约束）

以下模板为通用的 Command + CommandHandler 实现规范。CommandHandler 作为 Command 的内部静态类，与 Command 定义在同一文件中。具体包名根据项目实际情况确定。

### 包结构
```
domain/
  {子域名}/
    aggregate/        ← 聚合根
    command/          ← 命令定义（值对象）+ 命令处理器（内部静态类）
    event/            ← 领域事件
    model/            ← 值对象、枚举
    repository/        ← 仓储接口
    service/          ← 领域服务
```

### Command + Handler 模板
```java
package {basePackage}.domain.{子域}.command;

import {basePackage}.domain.{子域}.aggregate.{聚合根};
import {basePackage}.domain.{子域}.repository.{聚合根}Repository;
import {basePackage}.domain.{子域}.aggregate.{聚合根};
import {basePackage}.domain.{子域}.repository.{聚合根}Repository;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Component;

/**
 * {命令中文名}
 */
@Getter
@AllArgsConstructor
public final class {命令名}Command {

    // 命令参数（全部 final，命令是不可变值对象）
    private final String xxx;
    private final String yyy;

    /**
     * {命令中文名}处理器
     * Spring Bean，单例注入
     */
@Component
@AllArgsConstructor
public static class Handler {

        private final {聚合根}Repository {聚合根小写}Repository;
        // 如需其他依赖：领域服务、其他仓储等，通过构造器注入

        /**
         * 处理命令
         *
         * @param command 命令
         * @return 命令执行结果（如聚合ID），无返回值时用 void
         */
        public {返回类型} handle({命令名}Command command) {
            // 1. 加载聚合（已有聚合）或创建聚合（新建场景）
            {聚合根} aggregate = {聚合根小写}Repository.findById(...);

            // 2. 调用聚合的业务方法（业务逻辑在聚合内部）
            aggregate.doSomething(command.getXxx(), command.getYyy());

            // 3. 保存聚合（仓储负责持久化 + 发布领域事件）
            {聚合根小写}Repository.save(aggregate);

            // 4. 返回结果（可选）
            return aggregate.getId();
        }
    }
}
```

### 创建型命令示例
```java
@Getter
@AllArgsConstructor
public final class RegisterAccountCommand {

    private final String username;
    private final String password;
    private final String email;
    private final String phone;
    private final String verificationToken;

    /**
     * 注册账号命令处理器（创建型命令示例）
     * Spring Bean，单例注入
     */
    @Component
    @AllArgsConstructor
    public static class Handler {

        private final UserAccountRepository userAccountRepository;
        private final UsernameUniquenessChecker usernameUniquenessChecker;
        private final VerificationTokenVerifier verificationTokenVerifier;

        public UserId handle(RegisterAccountCommand command) {
            // 1. 前置校验（调用领域服务）
            usernameUniquenessChecker.check(new Username(command.getUsername()));
            verificationTokenVerifier.verify(command.getVerificationToken());

            // 2. 通过聚合的静态工厂方法创建聚合
            UserId userId = UserId.generate();
            Password password = Password.encrypt(command.getPassword(), passwordEncryptor);
            UserAccount account = UserAccount.create(
                    userId,
                    new Username(command.getUsername()),
                    password,
                    new Email(command.getEmail()),
                    new Phone(command.getPhone())
            );

            // 3. 保存聚合
            userAccountRepository.save(account);

            // 4. 返回聚合ID
            return userId;
        }
    }
}
```

### 操作型命令示例
```java
@Getter
@AllArgsConstructor
public final class ChangePasswordCommand {

    private final String userId;
    private final String oldPassword;
    private final String newPassword;

    /**
     * 修改密码命令处理器（操作型命令示例）
     * Spring Bean，单例注入
     */
    @Component
    @AllArgsConstructor
    public static class Handler {

        private final UserAccountRepository userAccountRepository;

        public void handle(ChangePasswordCommand command) {
            // 1. 加载聚合
            UserAccount account = userAccountRepository.findById(
                    new UserId(command.getUserId())
            );
            if (account == null) {
                throw new DomainException("USER_NOT_FOUND", "User not found");
            }

            // 2. 调用聚合业务方法
            account.changePassword(
                    command.getOldPassword(),
                    command.getNewPassword(),
                    passwordEncryptor
            );

            // 3. 保存聚合
            userAccountRepository.save(account);
        }
    }
}
```

### Command 强制规则

- `final class`，不可继承
- 所有字段 `private final`，命令不可变
- `@Getter @AllArgsConstructor`，无 setter
- 命令不包含业务逻辑，只是数据载体
- 命名：`{动词}{名词}Command`，如 `RegisterAccountCommand`

### CommandHandler 强制规则

1. **作为 Command 的内部静态类**：类名固定为 `Handler`，完整引用为 `{命令名}Command.Handler`
2. **一个 Command 对应一个 Handler**：内部静态类保证了 1:1 关系
3. **属于领域层**：随 Command 放在 `domain/{子域}/command/` 包下
4. **Spring Bean**：必须标注 `@Component`，由 Spring 管理为单例
5. **只有一个 public 方法 `handle()`**：接收对应的 Command，返回执行结果或 void
6. **依赖通过构造器注入**：`@AllArgsConstructor` + `private final` 字段
7. **不包含事务注解**：事务边界在领域模块之外（应用层）划分
8. **不直接操作数据库**：通过 Repository 接口操作聚合
9. **业务逻辑在聚合内部**：Handler 只做编排（加载 → 调用 → 保存），不做业务判断
10. **领域事件由聚合注册**：聚合内部调用 `registerEvent()`，Handler 不直接创建事件
11. **前置校验委托给领域服务**：如唯一性检查、权限验证等，通过注入的领域服务完成
12. **聚合不存在时抛出 DomainException**：不返回 null，不静默忽略

### handle() 方法的标准步骤

```
创建型命令：
  1. 前置校验（领域服务）
  2. 聚合静态工厂创建 → Aggregate.create(...)
  3. 保存聚合 → repository.save(aggregate)
  4. 返回聚合ID

操作型命令：
  1. 加载聚合 → repository.findById(...)
  2. 空值检查 → 不存在则抛 DomainException
  3. 调用聚合业务方法 → aggregate.doSomething(...)
  4. 保存聚合 → repository.save(aggregate)
  5. 返回结果（可选）

多聚合命令：
  1. 加载所有相关聚合
  2. 按业务顺序调用各聚合方法
  3. 逐个保存聚合
  4. 返回结果（可选）
```

### 禁止事项（违反即代码审查不通过）

- ❌ Handler 中写 if/else 业务判断逻辑（应在聚合内部）
- ❌ Handler 中直接 new DomainEvent（应由聚合 registerEvent）
- ❌ Handler 中注入 DAO/Mapper（应通过 Repository 接口）
- ❌ Handler 中加 @Transactional（事务在应用层）
- ❌ 一个 Handler 处理多种 Command
- ❌ Command 中包含业务逻辑方法
- ❌ 把 Handler 定义为独立的顶层类（必须是 Command 的内部静态类）
