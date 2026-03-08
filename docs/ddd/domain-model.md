# 领域模型设计文档

> 最后更新：2026-03-06
> 需求摘要：用户可注册/登录/登出/修改资料/修改或重置密码，管理员可禁用/启用/解锁账号，支持验证码校验与防刷规则。
> 限界上下文：身份与账号（identity）

## 1. 领域事件清单

| 编号 | 事件名称 | 类名 | 所属子域 | 所属聚合 | 业务含义 | 前置事件 |
|------|---------|------|---------|---------|---------|---------|
| E1 | 已发送验证码 | VerificationCodeSentEvent | verification | VerificationCode | 系统向目标（邮箱/手机号）发送验证码 | - |
| E2 | 已验证验证码 | VerificationCodeVerifiedEvent | verification | VerificationCode | 验证码校验通过，生成一次性验证凭证 | E1 |
| E3 | 验证码已过期 | VerificationCodeExpiredEvent | verification | VerificationCode | 验证码超过有效期失效 | E1 |
| E4 | 已注册账号 | AccountRegisteredEvent | account | UserAccount | 用户完成注册并创建账号 | E2 |
| E5 | 已登录 | AccountLoggedInEvent | account | UserAccount | 用户通过身份校验并登录成功 | E4 |
| E6 | 已登出 | AccountLoggedOutEvent | account | UserAccount | 用户主动退出登录 | E5 |
| E7 | 已修改个人信息 | ProfileUpdatedEvent | account | UserAccount | 用户修改昵称/头像等非敏感资料 | E4 |
| E8 | 已修改密码 | PasswordChangedEvent | account | UserAccount | 用户通过旧密码校验后修改密码 | E4 |
| E9 | 已重置密码 | PasswordResetEvent | account | UserAccount | 用户通过验证码重置密码 | E2, E4 |
| E10 | 已换绑手机号 | PhoneReboundEvent | account | UserAccount | 用户通过验证码换绑手机号 | E2, E4 |
| E11 | 已换绑邮箱 | EmailReboundEvent | account | UserAccount | 用户通过验证码换绑邮箱 | E2, E4 |
| E12 | 登录失败已记录 | LoginFailedEvent | account | UserAccount | 一次登录失败被记录并累计失败计数 | E4 |
| E13 | 已锁定账号 | AccountLockedEvent | account | UserAccount | 连续失败达到阈值，账号被锁定 | E12 |
| E14 | 已解锁账号 | AccountUnlockedEvent | account | UserAccount | 系统自动或管理员手动解锁账号 | E13 |
| E15 | 已禁用账号 | AccountDisabledEvent | account | UserAccount | 管理员将账号设为禁用状态 | E4 |
| E16 | 已启用账号 | AccountEnabledEvent | account | UserAccount | 管理员启用账号，结果状态由锁定时间决定 | E15 |

### 1.1 事件字段：VerificationCodeSentEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| verificationCodeId | VerificationCodeId | 验证码聚合 ID |
| target | VerificationTarget | 验证目标（邮箱或手机号） |
| purpose | CodePurpose | 验证码用途 |
| channel | VerificationChannel | 发送渠道 |
| expireAt | LocalDateTime | 过期时间 |
| createdAt | LocalDateTime | 发送时间 |

### 1.2 事件字段：VerificationCodeVerifiedEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| verificationCodeId | VerificationCodeId | 验证码聚合 ID |
| target | VerificationTarget | 验证目标 |
| purpose | CodePurpose | 验证码用途 |
| verificationToken | VerificationToken | 一次性验证凭证 |
| verifiedAt | LocalDateTime | 校验通过时间 |

### 1.3 事件字段：VerificationCodeExpiredEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| verificationCodeId | VerificationCodeId | 验证码聚合 ID |
| target | VerificationTarget | 验证目标 |
| purpose | CodePurpose | 验证码用途 |
| expiredAt | LocalDateTime | 失效时间 |

### 1.4 事件字段：AccountRegisteredEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| username | Username | 用户名 |
| email | Email? | 注册邮箱，可空 |
| phone | Phone? | 注册手机号，可空 |
| registeredAt | LocalDateTime | 注册时间 |

### 1.5 事件字段：AccountLoggedInEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| username | Username | 用户名 |
| loggedInAt | LocalDateTime | 登录成功时间 |

### 1.6 事件字段：AccountLoggedOutEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| loggedOutAt | LocalDateTime | 登出时间 |

### 1.7 事件字段：ProfileUpdatedEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| nickname | Nickname? | 新昵称，可空 |
| avatarUrl | AvatarUrl? | 新头像地址，可空 |
| updatedAt | LocalDateTime | 修改时间 |

### 1.8 事件字段：PasswordChangedEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| changedAt | LocalDateTime | 密码修改时间 |

### 1.9 事件字段：PasswordResetEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| resetAt | LocalDateTime | 密码重置时间 |

### 1.10 事件字段：PhoneReboundEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| newPhone | Phone | 新手机号 |
| reboundAt | LocalDateTime | 换绑完成时间 |

### 1.11 事件字段：EmailReboundEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| newEmail | Email | 新邮箱 |
| reboundAt | LocalDateTime | 换绑完成时间 |

### 1.12 事件字段：LoginFailedEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| username | Username | 用户名 |
| failedLoginCount | int | 当前累计失败次数 |
| occurredAt | LocalDateTime | 失败记录时间 |

### 1.13 事件字段：AccountLockedEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| lockCount | int | 当前锁定轮次 |
| lockedUntil | LocalDateTime | 锁定截止时间 |
| occurredAt | LocalDateTime | 锁定时间 |

### 1.14 事件字段：AccountUnlockedEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| operatorId | UserId? | 手动解锁操作人，可空；系统自动解锁时为空 |
| unlockedAt | LocalDateTime | 解锁时间 |

### 1.15 事件字段：AccountDisabledEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| reason | String | 禁用原因 |
| operatorId | UserId | 管理员操作人 ID |
| disabledAt | LocalDateTime | 禁用时间 |

### 1.16 事件字段：AccountEnabledEvent

| 字段名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 用户账号 ID |
| operatorId | UserId | 管理员操作人 ID |
| enabledResultStatus | AccountStatus | 启用后的结果状态 |
| enabledAt | LocalDateTime | 启用时间 |

## 2. 领域命令清单

| 编号 | 命令名称 | 类名 | 所属子域 | 触发者 | 目标聚合 | 命令类型 | 输入模型 | 前置条件 | 产生事件 |
|------|---------|------|---------|--------|---------|---------|---------|---------|---------|
| C1 | 发送验证码 | SendVerificationCodeCommand | verification | 用户 | VerificationCode | 创建型 | SendVerificationCodeParams | target 格式合法；同一 target+purpose 发送间隔满足 N 秒 | E1 |
| C2 | 校验验证码 | VerifyCodeCommand | verification | 用户 | VerificationCode | 操作型 | VerifyCodeParams | 验证码存在且状态为 PENDING；未过期；用途匹配 | E2 |
| C3 | 注册账号 | RegisterAccountCommand | account | 用户 | UserAccount | 创建型 | RegisterAccountParams | verificationToken 有效且用途为 REGISTER；用户名未被占用；email/phone 至少一个非空 | E4 |
| C4 | 登录 | LoginCommand | account | 用户 | UserAccount | 操作型 | LoginParams | 账号存在；账号非 DISABLED；若为 LOCKED 则需已过锁定时间 | E5 或 E12 |
| C5 | 登出 | LogoutCommand | account | 用户 | UserAccount | 操作型 | LogoutParams | 用户当前存在有效登录态 | E6 |
| C6 | 修改个人信息 | UpdateProfileCommand | account | 用户 | UserAccount | 操作型 | UpdateProfileParams | 账号状态为 ACTIVE | E7 |
| C7 | 修改密码 | ChangePasswordCommand | account | 用户 | UserAccount | 操作型 | ChangePasswordParams | 账号状态为 ACTIVE；oldPassword 校验通过 | E8 |
| C8 | 重置密码 | ResetPasswordCommand | account | 用户 | UserAccount | 操作型 | ResetPasswordParams | verificationToken 有效且用途为 RESET_PASSWORD；账号非 DISABLED | E9 |
| C9 | 换绑手机号 | RebindPhoneCommand | account | 用户 | UserAccount | 操作型 | RebindPhoneParams | 账号状态为 ACTIVE；verificationToken 用途为 REBIND_PHONE；newPhone 格式合法 | E10 |
| C10 | 换绑邮箱 | RebindEmailCommand | account | 用户 | UserAccount | 操作型 | RebindEmailParams | 账号状态为 ACTIVE；verificationToken 用途为 REBIND_EMAIL；newEmail 格式合法 | E11 |
| C11 | 禁用账号 | DisableAccountCommand | account | 管理员 | UserAccount | 操作型 | DisableAccountParams | 操作人具备管理员权限；账号状态为 ACTIVE 或 LOCKED | E15 |
| C12 | 启用账号 | EnableAccountCommand | account | 管理员 | UserAccount | 操作型 | EnableAccountParams | 操作人具备管理员权限；账号状态为 DISABLED | E16 |
| C13 | 锁定账号 | LockAccountCommand | account | 系统 | UserAccount | 操作型 | LockAccountParams | 连续登录失败次数达到 5 次 | E13 |
| C14 | 解锁账号 | UnlockAccountCommand | account | 系统/管理员 | UserAccount | 操作型 | UnlockAccountParams | 账号状态为 LOCKED | E14 |

### 2.1 命令参数：SendVerificationCodeCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| target | VerificationTarget | 验证目标 |
| purpose | CodePurpose | 验证码用途 |
| channel | VerificationChannel | 发送渠道 |

### 2.2 命令参数：VerifyCodeCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| target | VerificationTarget | 验证目标 |
| code | VerificationCodeValue | 用户输入验证码 |
| purpose | CodePurpose | 校验用途 |

### 2.3 命令参数：RegisterAccountCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| username | Username | 用户名 |
| plainPassword | PlainPassword | 明文密码 |
| email | Email? | 注册邮箱，可空 |
| phone | Phone? | 注册手机号，可空 |
| verificationToken | VerificationToken | 注册凭证 |

### 2.4 命令参数：LoginCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| username | Username | 用户名 |
| plainPassword | PlainPassword | 明文密码 |

### 2.5 命令参数：LogoutCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 当前用户 ID |

### 2.6 命令参数：UpdateProfileCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 当前用户 ID |
| nickname | Nickname? | 新昵称，可空 |
| avatarUrl | AvatarUrl? | 新头像地址，可空 |

### 2.7 命令参数：ChangePasswordCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 当前用户 ID |
| oldPlainPassword | PlainPassword | 旧密码 |
| newPlainPassword | PlainPassword | 新密码 |

### 2.8 命令参数：ResetPasswordCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| username | Username | 用户名 |
| newPlainPassword | PlainPassword | 新密码 |
| verificationToken | VerificationToken | 重置密码凭证 |

### 2.9 命令参数：RebindPhoneCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 当前用户 ID |
| newPhone | Phone | 新手机号 |
| verificationToken | VerificationToken | 换绑手机号凭证 |

### 2.10 命令参数：RebindEmailCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 当前用户 ID |
| newEmail | Email | 新邮箱 |
| verificationToken | VerificationToken | 换绑邮箱凭证 |

### 2.11 命令参数：DisableAccountCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| targetUserId | UserId | 目标账号 ID |
| reason | String | 禁用原因 |
| operatorId | UserId | 管理员操作人 ID |

### 2.12 命令参数：EnableAccountCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| targetUserId | UserId | 目标账号 ID |
| operatorId | UserId | 管理员操作人 ID |

### 2.13 命令参数：LockAccountCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 目标账号 ID |

### 2.14 命令参数：UnlockAccountCommand

| 参数名 | 类型 | 含义 |
|--------|------|------|
| userId | UserId | 目标账号 ID |
| operatorId | UserId? | 管理员操作人 ID，可空；系统自动解锁时为空 |

## 3. Policy 清单

| 编号 | 策略名称 | 类名 | 所属子域 | 监听事件 | 触发命令 | 业务规则描述 | 是否有状态 |
|------|---------|------|---------|---------|---------|-------------|-----------|
| P1 | 锁定到期自动解锁 | AccountLockAutoUnlockPolicy | account | E13 AccountLockedEvent | C14 UnlockAccountCommand | 账号被锁定后，依据 `lockedUntil` 由调度检查机制触发解锁；流程状态保存在 `UserAccount` 聚合内 | 否 |
| P2 | 禁用后会话失效（预留） | AccountDisabledSessionInvalidatePolicy | account | E15 AccountDisabledEvent | InvalidateSession（预留） | 当前无会话领域对象，先发布事件，后续接入会话系统再消费 | 否 |
| P3 | 重置密码后会话失效（预留） | PasswordResetSessionInvalidatePolicy | account | E9 PasswordResetEvent | InvalidateSession（预留） | 当前无会话领域对象，先发布事件，后续接入会话系统再消费 | 否 |

## 4. 聚合设计

### 4.1 聚合：验证码（VerificationCode）

- 所属子域：verification
- 聚合根：VerificationCode
- 聚合 ID：VerificationCodeId
- ID 值类型：UUID
- 承担的命令：C1 SendVerificationCodeCommand，C2 VerifyCodeCommand
- 产生的事件：E1 VerificationCodeSentEvent，E2 VerificationCodeVerifiedEvent，E3 VerificationCodeExpiredEvent

#### 内部状态数据

| 字段名 | 类型 | 分类 | 含义 |
|--------|------|------|------|
| verificationCodeId | VerificationCodeId | ID | 验证码聚合 ID |
| target | VerificationTarget | 值对象 | 验证目标 |
| code | VerificationCodeValue | 值对象 | 实际验证码 |
| purpose | CodePurpose | 枚举 | 验证码用途 |
| channel | VerificationChannel | 枚举 | 发送渠道 |
| status | VerificationCodeStatus | 枚举 | PENDING / VERIFIED / EXPIRED |
| verificationToken | VerificationToken? | 值对象 | 验证成功后生成的一次性凭证，可空 |
| expireAt | LocalDateTime | 时间 | 过期时间 |
| createdAt | LocalDateTime | 时间 | 创建时间 |
| verifiedAt | LocalDateTime? | 时间 | 校验成功时间，可空 |

#### 领域服务 / 端口

- VerificationCodeRepository：验证码聚合整存整取
- VerificationCodeThrottleChecker：校验同一 target + purpose 的发送间隔
- VerificationTokenIssuer：生成一次性验证码凭证

#### 不变量

- 验证码仅能在 `PENDING` 且未过期时被校验
- 验证码一旦 `VERIFIED` 或 `EXPIRED` 不可再次使用
- 同一 `target + purpose` 的验证码发送必须满足最小间隔 N 秒
- 每次校验成功最多生成一个 `VerificationToken`

### 4.2 聚合：用户账号（UserAccount）

- 所属子域：account
- 聚合根：UserAccount
- 聚合 ID：UserId
- ID 值类型：UUID
- 承担的命令：C3 RegisterAccountCommand，C4 LoginCommand，C5 LogoutCommand，C6 UpdateProfileCommand，C7 ChangePasswordCommand，C8 ResetPasswordCommand，C9 RebindPhoneCommand，C10 RebindEmailCommand，C11 DisableAccountCommand，C12 EnableAccountCommand，C13 LockAccountCommand，C14 UnlockAccountCommand
- 产生的事件：E4 AccountRegisteredEvent，E5 AccountLoggedInEvent，E6 AccountLoggedOutEvent，E7 ProfileUpdatedEvent，E8 PasswordChangedEvent，E9 PasswordResetEvent，E10 PhoneReboundEvent，E11 EmailReboundEvent，E12 LoginFailedEvent，E13 AccountLockedEvent，E14 AccountUnlockedEvent，E15 AccountDisabledEvent，E16 AccountEnabledEvent

#### 内部状态数据

| 字段名 | 类型 | 分类 | 含义 |
|--------|------|------|------|
| userId | UserId | ID | 用户账号 ID |
| username | Username | 值对象 | 用户名 |
| passwordHash | EncryptedPassword | 值对象 | 密码哈希 |
| email | Email? | 值对象 | 邮箱，可空 |
| phone | Phone? | 值对象 | 手机号，可空 |
| nickname | Nickname? | 值对象 | 昵称，可空 |
| avatarUrl | AvatarUrl? | 值对象 | 头像地址，可空 |
| status | AccountStatus | 枚举 | ACTIVE / DISABLED / LOCKED |
| disableReason | String? | 标量 | 禁用原因，可空 |
| failedLoginCount | int | 标量 | 当前累计登录失败次数 |
| lockCount | int | 标量 | 锁定轮次 |
| lockedUntil | LocalDateTime? | 时间 | 锁定截止时间，可空 |
| createdAt | LocalDateTime | 时间 | 创建时间 |
| updatedAt | LocalDateTime | 时间 | 最近更新时间 |
| lastLoginAt | LocalDateTime? | 时间 | 最近登录成功时间，可空 |
| lastLogoutAt | LocalDateTime? | 时间 | 最近登出时间，可空 |

#### 领域服务 / 端口

- UserAccountRepository：用户账号聚合整存整取
- UsernameUniquenessChecker：用户名唯一性校验
- VerificationTokenVerifier：一次性验证码凭证有效性校验
- PasswordEncryptor：密码加密与比对能力
- SessionStateChecker：校验当前用户是否存在有效登录态
- AdminPermissionChecker：校验管理员操作权限

#### 不变量

- `username` 不可变且在全局范围唯一
- `email` 与 `phone` 不能同时为空
- `DISABLED` 与 `LOCKED` 状态下不允许进行资料修改、密码变更、换绑敏感信息
- 连续失败达到 5 次进入 `LOCKED`，锁定时长按 `lockCount * 5` 分钟递增
- 解锁后 `failedLoginCount` 与 `lockCount` 均重置为 0
- 账号启用后的目标状态受 `lockedUntil` 约束：未过期为 `LOCKED`，过期为 `ACTIVE`

## 5. 聚合间关系

| 来源聚合 | 目标聚合 | 关系类型 | 说明 |
|---------|---------|---------|------|
| VerificationCode | UserAccount | 事件影响 + 值对象协作 | `VerificationCodeVerifiedEvent` 生成的 `VerificationToken` 被 `RegisterAccountCommand`、`ResetPasswordCommand`、`RebindPhoneCommand`、`RebindEmailCommand` 消费 |
| UserAccount | VerificationCode | 无直接关系 | 用户账号不持有验证码聚合引用，也不直接回查验证码聚合状态 |

## 6. 待确认问题

| 编号 | 问题描述 | 涉及阶段 | 状态 |
|------|---------|---------|------|
| - | 当前无阻塞代码生成的待确认问题 | - | 已确认 |
