# 领域模型设计文档

> 最后更新：2026-02-24
> 需求摘要：用户可注册/登录/登出/修改资料/修改或重置密码，管理员可禁用/启用/解锁账号，支持验证码校验与防刷规则。

## 1. 领域事件清单

| 编号 | 事件名称 | 类名 | 业务含义 | 前置事件 |
|------|---------|------|---------|---------|
| E1 | 已发送验证码 | VerificationCodeSentEvent | 系统向目标（邮箱/手机号）发送验证码 | - |
| E2 | 已验证验证码 | VerificationCodeVerifiedEvent | 验证码校验通过，生成一次性验证凭证 | E1 |
| E3 | 验证码已过期 | VerificationCodeExpiredEvent | 验证码超过有效期失效 | E1 |
| E4 | 已注册账号 | AccountRegisteredEvent | 用户完成注册并创建账号 | E2 |
| E5 | 已登录 | AccountLoggedInEvent | 用户通过身份校验并登录成功 | E4 |
| E6 | 已登出 | AccountLoggedOutEvent | 用户主动退出登录 | E5 |
| E7 | 已修改个人信息 | ProfileUpdatedEvent | 用户修改昵称/头像等非敏感资料 | E4 |
| E8 | 已修改密码 | PasswordChangedEvent | 用户通过旧密码校验后修改密码 | E4 |
| E9 | 已重置密码 | PasswordResetEvent | 用户通过验证码重置密码 | E2, E4 |
| E10 | 已换绑手机号 | PhoneReboundEvent | 用户通过验证码换绑手机号 | E2, E4 |
| E11 | 已换绑邮箱 | EmailReboundEvent | 用户通过验证码换绑邮箱 | E2, E4 |
| E12 | 登录失败已记录 | LoginFailedEvent | 一次登录失败被记录并累计失败计数 | E4 |
| E13 | 已锁定账号 | AccountLockedEvent | 连续失败达到阈值，账号被锁定 | E12 |
| E14 | 已解锁账号 | AccountUnlockedEvent | 系统自动或管理员手动解锁账号 | E13 |
| E15 | 已禁用账号 | AccountDisabledEvent | 管理员将账号设为禁用状态 | E4 |
| E16 | 已启用账号 | AccountEnabledEvent | 管理员启用账号，结果状态由锁定时间决定 | E15 |

## 2. 领域命令清单

| 编号 | 命令名称 | 类名 | 触发者 | 输入数据 | 前置条件 | 产生事件 |
|------|---------|------|--------|---------|---------|---------|
| C1 | 发送验证码 | SendVerificationCodeCommand | 用户 | target, purpose, channel | target 格式合法；同一 target+purpose 发送间隔满足 N 秒 | E1 |
| C2 | 校验验证码 | VerifyCodeCommand | 用户 | target, code, purpose | 验证码存在且状态为 PENDING；未过期；用途匹配 | E2 |
| C3 | 注册账号 | RegisterAccountCommand | 用户 | username, password, email?, phone?, verificationToken | verificationToken 有效且用途为 REGISTER；用户名未被占用；email/phone 至少一个非空 | E4 |
| C4 | 登录 | LoginCommand | 用户 | username, password | 账号存在；账号非 DISABLED；若为 LOCKED 则需已过锁定时间 | E5 或 E12 |
| C5 | 登出 | LogoutCommand | 用户 | userId | 用户当前存在有效登录态（业务约束） | E6 |
| C6 | 修改个人信息 | UpdateProfileCommand | 用户 | userId, nickname?, avatar? | 账号状态为 ACTIVE | E7 |
| C7 | 修改密码 | ChangePasswordCommand | 用户 | userId, oldPassword, newPassword | 账号状态为 ACTIVE；oldPassword 校验通过 | E8 |
| C8 | 重置密码 | ResetPasswordCommand | 用户 | username, newPassword, verificationToken | verificationToken 有效且用途为 RESET_PASSWORD；账号非 DISABLED | E9 |
| C9 | 换绑手机号 | RebindPhoneCommand | 用户 | userId, newPhone, verificationToken | 账号状态为 ACTIVE；verificationToken 用途为 REBIND_PHONE；newPhone 格式合法 | E10 |
| C10 | 换绑邮箱 | RebindEmailCommand | 用户 | userId, newEmail, verificationToken | 账号状态为 ACTIVE；verificationToken 用途为 REBIND_EMAIL；newEmail 格式合法 | E11 |
| C11 | 禁用账号 | DisableAccountCommand | 管理员 | targetUserId, reason, operatorId | 操作人具备管理员权限；账号状态为 ACTIVE 或 LOCKED | E15 |
| C12 | 启用账号 | EnableAccountCommand | 管理员 | targetUserId, operatorId | 操作人具备管理员权限；账号状态为 DISABLED | E16 |
| C13 | 锁定账号 | LockAccountCommand | 系统 | userId | 连续登录失败次数达到 5 次 | E13 |
| C14 | 解锁账号 | UnlockAccountCommand | 系统/管理员 | userId, operatorId? | 账号状态为 LOCKED | E14 |

## 3. Policy 清单

| 编号 | 策略名称 | 类名 | 监听事件 | 触发命令 | 业务规则描述 | 是否有状态 |
|------|---------|------|---------|---------|-------------|-----------|
| P1 | 锁定到期自动解锁 | AccountLockAutoUnlockPolicy | E13 AccountLockedEvent | C14 UnlockAccountCommand | 账号被锁定后，按 lockCount * 5 分钟延时触发解锁 | 是 |
| P2 | 禁用后会话失效（预留） | AccountDisabledSessionInvalidatePolicy | E15 AccountDisabledEvent | InvalidateSession（预留） | 当前无会话领域对象，先发布事件，后续接入会话系统再消费 | 否 |
| P3 | 重置密码后会话失效（预留） | PasswordResetSessionInvalidatePolicy | E9 PasswordResetEvent | InvalidateSession（预留） | 当前无会话领域对象，先发布事件，后续接入会话系统再消费 | 否 |

## 4. 聚合设计

### 4.1 聚合：验证码 (VerificationCode)
- 聚合根：VerificationCode
- 聚合 ID：VerificationCodeId（系统生成 UUID）
- 承担的命令：C1 SendVerificationCodeCommand, C2 VerifyCodeCommand
- 产生的事件：E1 VerificationCodeSentEvent, E2 VerificationCodeVerifiedEvent, E3 VerificationCodeExpiredEvent
- 内部状态数据：target, code, purpose, channel, status(PENDING/VERIFIED/EXPIRED), expireAt, createdAt
- 领域服务：
  - VerificationCodeRepository — 验证码聚合整存整取
  - VerificationCodeThrottlePolicy — 校验同一 target+purpose 的发送间隔
- 不变量：
  - 验证码仅能在 PENDING 且未过期时被校验
  - 验证码一旦 VERIFIED 或 EXPIRED 不可再次使用
  - 同一 target+purpose 的验证码发送必须满足最小间隔 N 秒

### 4.2 聚合：用户账号 (UserAccount)
- 聚合根：UserAccount
- 聚合 ID：UserId（系统生成 UUID/雪花）
- 承担的命令：C3 RegisterAccountCommand, C4 LoginCommand, C5 LogoutCommand, C6 UpdateProfileCommand, C7 ChangePasswordCommand, C8 ResetPasswordCommand, C9 RebindPhoneCommand, C10 RebindEmailCommand, C11 DisableAccountCommand, C12 EnableAccountCommand, C13 LockAccountCommand, C14 UnlockAccountCommand
- 产生的事件：E4 AccountRegisteredEvent, E5 AccountLoggedInEvent, E6 AccountLoggedOutEvent, E7 ProfileUpdatedEvent, E8 PasswordChangedEvent, E9 PasswordResetEvent, E10 PhoneReboundEvent, E11 EmailReboundEvent, E12 LoginFailedEvent, E13 AccountLockedEvent, E14 AccountUnlockedEvent, E15 AccountDisabledEvent, E16 AccountEnabledEvent
- 内部状态数据：userId, username, password, email, phone, nickname, avatar, accountStatus(ACTIVE/DISABLED/LOCKED), disableReason, failedLoginCount, lockCount, lockedUntil, createdAt, updatedAt
- 领域服务：
  - UserAccountRepository — 用户账号聚合整存整取
  - UsernameUniquenessChecker — 用户名唯一性校验
  - VerificationTokenVerifier — 一次性验证码凭证有效性校验
  - PasswordEncryptor — 密码加密与比对能力
- 不变量：
  - username 不可变且在全局范围唯一
  - email 与 phone 不能同时为空
  - DISABLED 与 LOCKED 状态下不允许进行资料修改、密码变更、换绑敏感信息
  - 连续失败达到 5 次进入 LOCKED，锁定时长按 lockCount * 5 分钟递增
  - 解锁后 failedLoginCount 与 lockCount 均重置为 0
  - 账号启用后的目标状态受 lockedUntil 约束：未过期为 LOCKED，过期为 ACTIVE

## 5. 聚合间关系

VerificationCode 聚合通过 E2 VerificationCodeVerifiedEvent 产生一次性 verificationToken，UserAccount 聚合在 C3/C8/C9/C10 中消费该凭证完成注册、重置密码、换绑手机号、换绑邮箱。两个聚合通过凭证值对象协作，不直接持有对方聚合引用，仅通过事件和命令形成低耦合关系。

## 6. 待确认问题

| 编号 | 问题描述 | 涉及阶段 | 状态 |
|------|---------|---------|------|
| Q1 | 禁用后可否恢复 | 阶段 1/2/4 | 已确认：可恢复（EnableAccount） |
| Q2 | 登录失败锁定规则 | 阶段 2/4 | 已确认：失败 5 次锁定，基础时长 5 分钟 |
| Q3 | 自动解锁后的 lockCount 处理 | 阶段 4/5 | 已确认：自动解锁与手动解锁都重置 lockCount=0 |
| Q4 | 验证码用途是否扩展 | 阶段 1/4 | 已确认：支持 REGISTER/RESET_PASSWORD/REBIND_PHONE/REBIND_EMAIL |
| Q5 | 换绑是否双重认证 | 阶段 2/3 | 已确认：不需要双重认证 |
| Q6 | 防刷规则是否含每日上限 | 阶段 2/4 | 已确认：仅限制发送间隔秒数，不设每日上限 |
| Q7 | 会话失效策略是否立即落地 | 阶段 3 | 已确认：先发出事件，不进行处理 |
