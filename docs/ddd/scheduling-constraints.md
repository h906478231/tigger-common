# 定时/调度实现约束

> 最后更新：2026-03-06
> 适用对象：AccountLockAutoUnlockPolicy
> 目标：收紧“账号锁定到期自动解锁”的实现边界，避免错误实现为“锁定事件发生后立即解锁”。

## 1. 职责边界

- `AccountLockAutoUnlockPolicy` 是领域规则对象，不负责定时器注册、任务持久化、线程调度。
- 调度器/定时任务属于 adapter / infrastructure；当前 demo 未单独拆模块时，可暂放在应用层外缘包，但语义上仍视为调度适配器。
- 调度器只能在到期时触发解锁，不得在 `AccountLockedEvent` 发生当下立即调用 `UnlockAccountCommand`。

## 2. 事实来源

- 自动解锁的唯一事实来源是 `UserAccount.lockedUntil` 与当前账号状态。
- `AccountLockedEvent` 只负责暴露“需要在未来某时检查解锁”的事实，不等于“现在就解锁”。
- 流程状态保存在 `UserAccount` 聚合内，不额外引入独立 SAGA 状态。

## 3. 触发条件

调度器触发自动解锁前，必须同时满足：

1. 账号当前状态仍为 `LOCKED`。
2. `lockedUntil` 不为空。
3. `lockedUntil <= now`。
4. 自动解锁调用 `UnlockAccountCommand` 时，`operatorId = null`，表示系统触发。

## 4. 实现约束

- 不允许在 `@EventListener(AccountLockedEvent)` 中直接调用 `UnlockAccountCommandHandler`。
- 允许两种实现方式：
  - 持久化延时调度：记录到期时间，到期后触发解锁。
  - 周期扫描：按固定周期扫描 `lockedUntil <= now` 的锁定账号，再逐个调用解锁命令。
- 若使用周期扫描，扫描查询必须只读取“当前仍锁定且已到期”的账号，避免无效触发。
- 若同一账号被重复触发，命令处理必须保持幂等语义：已解锁或状态已变化时不得产生错误副作用。
- 调度失败允许重试，但每次重试前都必须重新校验聚合当前状态。

## 5. 一致性约束

- 调度注册与账号锁定写模型不要求跨进程强一致；但解锁命令本身必须在单个本地事务内完成。
- 自动解锁是延迟触发，不承诺精确到秒；只承诺“到期后最终触发”。
- 若系统停机错过触发时间，恢复后应按 `lockedUntil <= now` 补偿执行，而不是丢弃。

## 6. demo 落地建议

当前 `tigger-ddd-demo` 推荐实现方式：

1. 保持 `AccountLockAutoUnlockPolicy` 为纯领域规则对象，只暴露“是否到期”和“到期时触发解锁”的方法。
2. 后续若补调度代码，在应用层或外层 adapter 增加 `AccountAutoUnlockScheduler`。
3. 调度器读取到期账号后，构造 `AccountLockedEvent` 或直接调用 `AccountLockAutoUnlockPolicy.triggerIfDue(...)`。
4. 不实现会话失效、MQ、Outbox 等与自动解锁无关的基础设施逻辑。

## 7. 禁止事项

- ❌ 锁定事件一发生就立即自动解锁。
- ❌ 在领域 Policy 内创建定时线程、`sleep` 或内存级延时任务。
- ❌ 不校验 `lockedUntil` 就直接调用解锁命令。
- ❌ 用外部调度结果反向覆盖聚合当前状态。