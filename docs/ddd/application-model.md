# 应用编排设计文档

> 最后更新：2026-03-15
> 需求摘要：用户可注册、登录、登出、修改资料、修改或重置密码；管理员可禁用、启用、解锁账号；支持验证码校验与防刷规则。
> 依赖领域基线：docs/ddd/domain-model.md

## 1. 模块与依赖约束
- 领域代码组织：优先独立领域模块 `identity-domain`；若当前项目不拆模块，则统一使用 `cn.tigger.ddddomain.identity` 作为领域代码包根。
- 应用代码组织：优先独立应用模块 `identity-application`；若当前项目不拆模块，则统一使用 `cn.tigger.application.identity` 作为应用层包根。
- 依赖方向：domain 不依赖 application；application 只能依赖 domain 公开接口，不得依赖聚合实现包。
- 领域公开接口包：
  - 独立模块时：`cn.tigger.identity.domain.api`
  - 单模块隔离时：`cn.tigger.ddddomain.identity.api`
- 领域公开入口形态：应用层默认依赖专用处理器实现类 `XxxCommandHandler`；如需明确输入/输出签名，可写成 `XxxCommandHandler : CommandHandler<XxxCommand, XxxResult>`。

## 2. 应用服务清单

| 编号 | 应用服务 | 所属子域 | 负责用例 | 依赖的领域公开入口（如 `XxxCommandHandler`） |
|------|---------|---------|---------|------------------|
| A1 | VerificationApplicationService | verification | U1, U2 | SendVerificationCodeCommandHandler : CommandHandler<SendVerificationCodeCommand, VerificationCodeId>, VerifyCodeCommandHandler : CommandHandler<VerifyCodeCommand, VerificationToken> |
| A2 | AccountApplicationService | account | U3, U4, U5, U6, U7, U8, U9, U10 | RegisterAccountCommandHandler : CommandHandler<RegisterAccountCommand, UserId>, LoginCommandHandler : CommandHandler<LoginCommand, LoginCommandResult>, LogoutCommandHandler : CommandHandler<LogoutCommand, Void>, UpdateProfileCommandHandler : CommandHandler<UpdateProfileCommand, Void>, ChangePasswordCommandHandler : CommandHandler<ChangePasswordCommand, Void>, ResetPasswordCommandHandler : CommandHandler<ResetPasswordCommand, Void>, RebindPhoneCommandHandler : CommandHandler<RebindPhoneCommand, Void>, RebindEmailCommandHandler : CommandHandler<RebindEmailCommand, Void> |
| A3 | AccountAdminApplicationService | account | U11, U12, U13 | DisableAccountCommandHandler : CommandHandler<DisableAccountCommand, Void>, EnableAccountCommandHandler : CommandHandler<EnableAccountCommand, Void>, UnlockAccountCommandHandler : CommandHandler<UnlockAccountCommand, Void> |

## 3. 用例清单

| 编号 | 用例名称 | 应用服务 | 方法名 | 请求模型 | 调用的领域入口（如 `XxxCommandHandler`） | 命令序列 | 一致性要求 | 事务边界 | 外部协作类型 | 执行方式 | 失败语义 | 返回模型 |
|------|---------|---------|-------|---------|---------------|---------|-----------|---------|-------------|---------|---------|---------|
| U1 | 发送验证码 | VerificationApplicationService | sendVerificationCode | SendVerificationCodeReq | SendVerificationCodeCommandHandler : CommandHandler<SendVerificationCodeCommand, VerificationCodeId> | C1 | 强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | CommandResultDTO |
| U2 | 校验验证码 | VerificationApplicationService | verifyCode | VerifyCodeReq | VerifyCodeCommandHandler : CommandHandler<VerifyCodeCommand, VerificationToken> | C2 | 强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | VerificationTokenDTO |
| U3 | 注册账号 | AccountApplicationService | registerAccount | RegisterAccountReq | RegisterAccountCommandHandler : CommandHandler<RegisterAccountCommand, UserId> | C3 | 强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | UserIdDTO |
| U4 | 登录 | AccountApplicationService | login | LoginReq | LoginCommandHandler : CommandHandler<LoginCommand, LoginCommandResult> | C4 | 强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | LoginResultDTO |
| U5 | 登出 | AccountApplicationService | logout | LogoutReq | LogoutCommandHandler : CommandHandler<LogoutCommand, Void> | C5 | 强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | CommandResultDTO |
| U6 | 修改个人信息 | AccountApplicationService | updateProfile | UpdateProfileReq | UpdateProfileCommandHandler : CommandHandler<UpdateProfileCommand, Void> | C6 | 强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | CommandResultDTO |
| U7 | 修改密码 | AccountApplicationService | changePassword | ChangePasswordReq | ChangePasswordCommandHandler : CommandHandler<ChangePasswordCommand, Void> | C7 | 强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | CommandResultDTO |
| U8 | 重置密码 | AccountApplicationService | resetPassword | ResetPasswordReq | ResetPasswordCommandHandler : CommandHandler<ResetPasswordCommand, Void> | C8 | 核心写模型强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | CommandResultDTO |
| U9 | 换绑手机号 | AccountApplicationService | rebindPhone | RebindPhoneReq | RebindPhoneCommandHandler : CommandHandler<RebindPhoneCommand, Void> | C9 | 强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | CommandResultDTO |
| U10 | 换绑邮箱 | AccountApplicationService | rebindEmail | RebindEmailReq | RebindEmailCommandHandler : CommandHandler<RebindEmailCommand, Void> | C10 | 强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | CommandResultDTO |
| U11 | 禁用账号 | AccountAdminApplicationService | disableAccount | DisableAccountReq | DisableAccountCommandHandler : CommandHandler<DisableAccountCommand, Void> | C11 | 核心写模型强一致；会话失效后续最终一致（预留） | 单事务 | 无 | 同步编排 + 提交后事件（预留） | 核心写模型同事务回滚；后续动作重试直到成功 | CommandResultDTO |
| U12 | 启用账号 | AccountAdminApplicationService | enableAccount | EnableAccountReq | EnableAccountCommandHandler : CommandHandler<EnableAccountCommand, Void> | C12 | 强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | CommandResultDTO |
| U13 | 手动解锁账号 | AccountAdminApplicationService | unlockAccount | UnlockAccountReq | UnlockAccountCommandHandler : CommandHandler<UnlockAccountCommand, Void> | C14 | 强一致 | 单事务 | 无 | 同步编排 | 同事务回滚 | CommandResultDTO |

## 4. 请求模型

### 4.1 SendVerificationCodeReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| target | String | 是 | 验证目标原始输入 |
| purpose | String | 是 | 验证码用途 |
| channel | String | 是 | 发送渠道 |

### 4.2 VerifyCodeReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| target | String | 是 | 验证目标原始输入 |
| code | String | 是 | 用户输入验证码 |
| purpose | String | 是 | 校验用途 |

### 4.3 RegisterAccountReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 明文密码 |
| email | String | 否 | 注册邮箱 |
| phone | String | 否 | 注册手机号 |
| verificationToken | String | 是 | 注册凭证 |

### 4.4 LoginReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 明文密码 |

### 4.5 LogoutReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| userId | String | 是 | 当前用户 ID |

### 4.6 UpdateProfileReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| userId | String | 是 | 当前用户 ID |
| nickname | String | 否 | 新昵称 |
| avatarUrl | String | 否 | 新头像地址 |

### 4.7 ChangePasswordReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| userId | String | 是 | 当前用户 ID |
| oldPassword | String | 是 | 旧密码 |
| newPassword | String | 是 | 新密码 |

### 4.8 ResetPasswordReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| newPassword | String | 是 | 新密码 |
| verificationToken | String | 是 | 重置密码凭证 |

### 4.9 RebindPhoneReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| userId | String | 是 | 当前用户 ID |
| newPhone | String | 是 | 新手机号 |
| verificationToken | String | 是 | 换绑手机号凭证 |

### 4.10 RebindEmailReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| userId | String | 是 | 当前用户 ID |
| newEmail | String | 是 | 新邮箱 |
| verificationToken | String | 是 | 换绑邮箱凭证 |

### 4.11 DisableAccountReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| targetUserId | String | 是 | 目标账号 ID |
| reason | String | 是 | 禁用原因 |
| operatorId | String | 是 | 管理员操作人 ID |

### 4.12 EnableAccountReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| targetUserId | String | 是 | 目标账号 ID |
| operatorId | String | 是 | 管理员操作人 ID |

### 4.13 UnlockAccountReq
| 字段名 | 类型 | 必填 | 含义 |
|--------|------|------|------|
| userId | String | 是 | 目标账号 ID |
| operatorId | String | 是 | 管理员操作人 ID |

## 5. 返回模型

### 5.1 CommandResultDTO
| 字段名 | 类型 | 来源 | 含义 |
|--------|------|------|------|
| success | boolean | 应用层封装 | 用例是否成功 |
| code | String | 应用层封装 | 结果码 |
| message | String | 应用层封装 | 结果消息 |

### 5.2 VerificationTokenDTO
| 字段名 | 类型 | 来源 | 含义 |
|--------|------|------|------|
| verificationToken | String | VerifyCodeCommand 结果 | 一次性验证凭证 |
| purpose | String | VerifyCodeCommand 结果 | 凭证用途 |

### 5.3 UserIdDTO
| 字段名 | 类型 | 来源 | 含义 |
|--------|------|------|------|
| userId | String | RegisterAccountCommand 结果 | 新注册用户 ID |

### 5.4 LoginResultDTO
| 字段名 | 类型 | 来源 | 含义 |
|--------|------|------|------|
| success | boolean | LoginCommand 结果 | 登录是否成功 |
| userId | String? | LoginCommand 结果 | 登录成功时返回用户 ID |
| accountStatus | String | LoginCommand 结果 | 当前账号状态 |
| lockedUntil | String? | LoginCommand 结果 | 锁定截止时间，未锁定时为空 |
| message | String | 应用层封装 | 登录结果描述 |

## 6. 应用编排约束
- `LockAccountCommand` 已删除。「连续失败 5 次→锁定」是 `UserAccount` 聚合不变量，由 C4（LoginCommand）执行时聚合内部自动完成，不再作为独立命令存在。
- `UnlockAccountCommand` 同时存在系统自动解锁与管理员手动解锁两种触发方式；本文档仅覆盖管理员手动解锁用例，自动解锁仍由 Policy / Scheduler 编排。
- C4（LoginCommand）执行时，聚合内部可能产生多种事件组合：E5（登录成功）/ E12（登录失败）/ E12+E13（失败并触发锁定）/ E14+E5（自动解锁后登录成功）/ E14+E12（自动解锁后登录失败）。这些均在单个命令的单事务内完成。
- `InvalidateSession` 相关动作仍处于预留状态，不生成对应 Application Service；后续如接入会话系统，应走提交后事件或 Outbox 链路。
- `AccountLockAutoUnlockPolicy` 的定时/调度落地约束见 `docs/ddd/scheduling-constraints.md`。
- 若后续新增跨事务远程写入、补偿或等待外部回调的身份流程，必须先补充 Saga/流程管理器建模，不得按当前单事务应用编排直接实现。
- 若后续不拆独立领域模块，则领域代码统一落到 `cn.tigger.ddddomain.identity` 包根，应用层统一落到 `cn.tigger.application.identity`。

## 7. 待确认问题
| 编号 | 问题描述 | 涉及用例 | 影响决策 | 状态 |
|------|---------|---------|---------|------|
| - | 当前无阻塞当前编码工作的待确认问题 | - | - | 已确认 |
