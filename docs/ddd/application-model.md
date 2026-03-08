# 搴旂敤缂栨帓璁捐鏂囨。

> 鏈€鍚庢洿鏂帮細2026-03-06
> 闇€姹傛憳瑕侊細鐢ㄦ埛鍙敞鍐?鐧诲綍/鐧诲嚭/淇敼璧勬枡/淇敼鎴栭噸缃瘑鐮侊紝绠＄悊鍛樺彲绂佺敤/鍚敤/瑙ｉ攣璐﹀彿锛屾敮鎸侀獙璇佺爜鏍￠獙涓庨槻鍒疯鍒欍€?> 渚濊禆棰嗗煙鍩虹嚎锛歞ocs/ddd/domain-model.md

## 1. 妯″潡涓庝緷璧栫害鏉?
- 棰嗗煙浠ｇ爜缁勭粐锛氫紭鍏堢嫭绔嬮鍩熸ā鍧?`identity-domain`锛涜嫢褰撳墠椤圭洰涓嶆媶妯″潡锛屽垯缁熶竴浣跨敤 `cn.tigger.ddddomain.identity` 浣滀负棰嗗煙浠ｇ爜鍖呮牴
- 搴旂敤浠ｇ爜缁勭粐锛氫紭鍏堢嫭绔嬪簲鐢ㄦā鍧?`identity-application`锛涜嫢褰撳墠椤圭洰涓嶆媶妯″潡锛屽垯缁熶竴浣跨敤 `cn.tigger.application.identity` 浣滀负搴旂敤灞傚寘鏍?- 渚濊禆鏂瑰悜锛歞omain 涓嶄緷璧?application锛沘pplication 鍙兘渚濊禆 domain 鍏紑鎺ュ彛锛屼笉寰椾緷璧栬仛鍚堝疄鐜板寘
- 棰嗗煙鍏紑鎺ュ彛鍖咃細
  - 鐙珛妯″潡鏃讹細`cn.tigger.identity.domain.api`
  - 鍗曟ā鍧楅殧绂绘椂锛歚cn.tigger.ddddomain.identity.api`
- 领域公开入口形态：应用层默认依赖专用处理器实现类 `XxxCommandHandler`；如需明确输入/输出签名，可写成 `XxxCommandHandler : CommandHandler<XxxCommand, XxxResult>`
## 2. 搴旂敤鏈嶅姟娓呭崟

| 编号 | 应用服务 | 所属子域 | 负责用例 | 依赖的领域公开入口（如 `XxxCommandHandler`） |
|------|---------|---------|---------|------------------|
| A1 | VerificationApplicationService | verification | U1, U2 | SendVerificationCodeCommandHandler : CommandHandler<SendVerificationCodeCommand, VerificationCodeId>, VerifyCodeCommandHandler : CommandHandler<VerifyCodeCommand, VerificationToken> |
| A2 | AccountApplicationService | account | U3, U4, U5, U6, U7, U8, U9, U10 | RegisterAccountCommandHandler : CommandHandler<RegisterAccountCommand, UserId>, LoginCommandHandler : CommandHandler<LoginCommand, LoginCommandResult>, LogoutCommandHandler : CommandHandler<LogoutCommand, Void>, UpdateProfileCommandHandler : CommandHandler<UpdateProfileCommand, Void>, ChangePasswordCommandHandler : CommandHandler<ChangePasswordCommand, Void>, ResetPasswordCommandHandler : CommandHandler<ResetPasswordCommand, Void>, RebindPhoneCommandHandler : CommandHandler<RebindPhoneCommand, Void>, RebindEmailCommandHandler : CommandHandler<RebindEmailCommand, Void> |
| A3 | AccountAdminApplicationService | account | U11, U12, U13 | DisableAccountCommandHandler : CommandHandler<DisableAccountCommand, Void>, EnableAccountCommandHandler : CommandHandler<EnableAccountCommand, Void>, UnlockAccountCommandHandler : CommandHandler<UnlockAccountCommand, Void> |

## 3. 鐢ㄤ緥娓呭崟

| 编号 | 用例名称 | 应用服务 | 方法名 | 请求模型 | 调用的领域入口（如 `XxxCommandHandler`） | 命令序列 | 一致性要求 | 事务边界 | 返回模型 |
|------|---------|---------|-------|---------|---------------|---------|-----------|---------|---------|
| U1 | 发送验证码 | VerificationApplicationService | sendVerificationCode | SendVerificationCodeReq | SendVerificationCodeCommandHandler : CommandHandler<SendVerificationCodeCommand, VerificationCodeId> | C1 | 强一致 | 单事务 | CommandResultDTO |
| U2 | 校验验证码 | VerificationApplicationService | verifyCode | VerifyCodeReq | VerifyCodeCommandHandler : CommandHandler<VerifyCodeCommand, VerificationToken> | C2 | 强一致 | 单事务 | VerificationTokenDTO |
| U3 | 注册账号 | AccountApplicationService | registerAccount | RegisterAccountReq | RegisterAccountCommandHandler : CommandHandler<RegisterAccountCommand, UserId> | C3 | 强一致 | 单事务 | UserIdDTO |
| U4 | 登录 | AccountApplicationService | login | LoginReq | LoginCommandHandler : CommandHandler<LoginCommand, LoginCommandResult> | C4 | 强一致 | 单事务 | LoginResultDTO |
| U5 | 登出 | AccountApplicationService | logout | LogoutReq | LogoutCommandHandler : CommandHandler<LogoutCommand, Void> | C5 | 强一致 | 单事务 | CommandResultDTO |
| U6 | 修改个人信息 | AccountApplicationService | updateProfile | UpdateProfileReq | UpdateProfileCommandHandler : CommandHandler<UpdateProfileCommand, Void> | C6 | 强一致 | 单事务 | CommandResultDTO |
| U7 | 修改密码 | AccountApplicationService | changePassword | ChangePasswordReq | ChangePasswordCommandHandler : CommandHandler<ChangePasswordCommand, Void> | C7 | 强一致 | 单事务 | CommandResultDTO |
| U8 | 重置密码 | AccountApplicationService | resetPassword | ResetPasswordReq | ResetPasswordCommandHandler : CommandHandler<ResetPasswordCommand, Void> | C8 | 核心写模型强一致；会话失效事件后续最终一致（预留） | 单事务 | CommandResultDTO |
| U9 | 换绑手机号 | AccountApplicationService | rebindPhone | RebindPhoneReq | RebindPhoneCommandHandler : CommandHandler<RebindPhoneCommand, Void> | C9 | 强一致 | 单事务 | CommandResultDTO |
| U10 | 换绑邮箱 | AccountApplicationService | rebindEmail | RebindEmailReq | RebindEmailCommandHandler : CommandHandler<RebindEmailCommand, Void> | C10 | 强一致 | 单事务 | CommandResultDTO |
| U11 | 禁用账号 | AccountAdminApplicationService | disableAccount | DisableAccountReq | DisableAccountCommandHandler : CommandHandler<DisableAccountCommand, Void> | C11 | 核心写模型强一致；会话失效事件后续最终一致（预留） | 单事务 | CommandResultDTO |
| U12 | 启用账号 | AccountAdminApplicationService | enableAccount | EnableAccountReq | EnableAccountCommandHandler : CommandHandler<EnableAccountCommand, Void> | C12 | 强一致 | 单事务 | CommandResultDTO |
| U13 | 手动解锁账号 | AccountAdminApplicationService | unlockAccount | UnlockAccountReq | UnlockAccountCommandHandler : CommandHandler<UnlockAccountCommand, Void> | C14 | 强一致 | 单事务 | CommandResultDTO |

## 4. 璇锋眰妯″瀷

### 4.1 SendVerificationCodeReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| target | String | 鏄?| 楠岃瘉鐩爣鍘熷杈撳叆 |
| purpose | String | 鏄?| 楠岃瘉鐮佺敤閫?|
| channel | String | 鏄?| 鍙戦€佹笭閬?|

### 4.2 VerifyCodeReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| target | String | 鏄?| 楠岃瘉鐩爣鍘熷杈撳叆 |
| code | String | 鏄?| 鐢ㄦ埛杈撳叆楠岃瘉鐮?|
| purpose | String | 鏄?| 鏍￠獙鐢ㄩ€?|

### 4.3 RegisterAccountReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| username | String | 鏄?| 鐢ㄦ埛鍚?|
| password | String | 鏄?| 鏄庢枃瀵嗙爜 |
| email | String | 鍚?| 娉ㄥ唽閭 |
| phone | String | 鍚?| 娉ㄥ唽鎵嬫満鍙?|
| verificationToken | String | 鏄?| 娉ㄥ唽鍑瘉 |

### 4.4 LoginReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| username | String | 鏄?| 鐢ㄦ埛鍚?|
| password | String | 鏄?| 鏄庢枃瀵嗙爜 |

### 4.5 LogoutReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| userId | String | 鏄?| 褰撳墠鐢ㄦ埛 ID |

### 4.6 UpdateProfileReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| userId | String | 鏄?| 褰撳墠鐢ㄦ埛 ID |
| nickname | String | 鍚?| 鏂版樀绉?|
| avatarUrl | String | 鍚?| 鏂板ご鍍忓湴鍧€ |

### 4.7 ChangePasswordReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| userId | String | 鏄?| 褰撳墠鐢ㄦ埛 ID |
| oldPassword | String | 鏄?| 鏃у瘑鐮?|
| newPassword | String | 鏄?| 鏂板瘑鐮?|

### 4.8 ResetPasswordReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| username | String | 鏄?| 鐢ㄦ埛鍚?|
| newPassword | String | 鏄?| 鏂板瘑鐮?|
| verificationToken | String | 鏄?| 閲嶇疆瀵嗙爜鍑瘉 |

### 4.9 RebindPhoneReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| userId | String | 鏄?| 褰撳墠鐢ㄦ埛 ID |
| newPhone | String | 鏄?| 鏂版墜鏈哄彿 |
| verificationToken | String | 鏄?| 鎹㈢粦鎵嬫満鍙峰嚟璇?|

### 4.10 RebindEmailReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| userId | String | 鏄?| 褰撳墠鐢ㄦ埛 ID |
| newEmail | String | 鏄?| 鏂伴偖绠?|
| verificationToken | String | 鏄?| 鎹㈢粦閭鍑瘉 |

### 4.11 DisableAccountReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| targetUserId | String | 鏄?| 鐩爣璐﹀彿 ID |
| reason | String | 鏄?| 绂佺敤鍘熷洜 |
| operatorId | String | 鏄?| 绠＄悊鍛樻搷浣滀汉 ID |

### 4.12 EnableAccountReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| targetUserId | String | 鏄?| 鐩爣璐﹀彿 ID |
| operatorId | String | 鏄?| 绠＄悊鍛樻搷浣滀汉 ID |

### 4.13 UnlockAccountReq

| 瀛楁鍚?| 绫诲瀷 | 蹇呭～ | 鍚箟 |
|--------|------|------|------|
| userId | String | 鏄?| 鐩爣璐﹀彿 ID |
| operatorId | String | 鏄?| 绠＄悊鍛樻搷浣滀汉 ID |

## 5. 杩斿洖妯″瀷

### 5.1 CommandResultDTO

| 瀛楁鍚?| 绫诲瀷 | 鏉ユ簮 | 鍚箟 |
|--------|------|------|------|
| success | boolean | 搴旂敤灞傚皝瑁?| 鐢ㄤ緥鏄惁鎴愬姛 |
| code | String | 搴旂敤灞傚皝瑁?| 缁撴灉鐮?|
| message | String | 搴旂敤灞傚皝瑁?| 缁撴灉娑堟伅 |

### 5.2 VerificationTokenDTO

| 瀛楁鍚?| 绫诲瀷 | 鏉ユ簮 | 鍚箟 |
|--------|------|------|------|
| verificationToken | String | VerifyCodeCommand 缁撴灉 | 涓€娆℃€ч獙璇佸嚟璇?|
| purpose | String | VerifyCodeCommand 缁撴灉 | 鍑瘉鐢ㄩ€?|

### 5.3 UserIdDTO

| 瀛楁鍚?| 绫诲瀷 | 鏉ユ簮 | 鍚箟 |
|--------|------|------|------|
| userId | String | RegisterAccountCommand 缁撴灉 | 鏂版敞鍐岀敤鎴?ID |

### 5.4 LoginResultDTO

| 瀛楁鍚?| 绫诲瀷 | 鏉ユ簮 | 鍚箟 |
|--------|------|------|------|
| success | boolean | LoginCommand 缁撴灉 | 鐧诲綍鏄惁鎴愬姛 |
| userId | String? | LoginCommand 缁撴灉 | 鐧诲綍鎴愬姛鏃惰繑鍥炵敤鎴?ID |
| accountStatus | String | LoginCommand 缁撴灉 | 褰撳墠璐﹀彿鐘舵€?|
| lockedUntil | String? | LoginCommand 缁撴灉 | 閿佸畾鎴鏃堕棿锛屾湭閿佸畾涓虹┖ |
| message | String | 搴旂敤灞傚皝瑁?| 鐧诲綍缁撴灉鎻忚堪 |

## 6. 搴旂敤缂栨帓绾︽潫涓庡緟纭闂

- `LockAccountCommand` 灞炰簬绛栫暐椹卞姩鐨勫唴閮ㄥ懡浠わ紝涓嶄綔涓哄閮?Application Service 鐢ㄤ緥鏆撮湶
- `UnlockAccountCommand` 鍚屾椂瀛樺湪绯荤粺鑷姩瑙ｉ攣涓庣鐞嗗憳鎵嬪姩瑙ｉ攣涓ょ瑙﹀彂鏂瑰紡锛涙湰鏂囦欢浠呰鐩栫鐞嗗憳鎵嬪姩瑙ｉ攣鐢ㄤ緥锛岃嚜鍔ㄨВ閿佷粛鐢?Policy / Scheduler 缂栨帓
- `InvalidateSession` 鐩稿叧鍔ㄤ綔浠嶅浜庨鐣欑姸鎬侊紝鏈枃浠朵笉鐢熸垚瀵瑰簲 Application Service锛岀敤棰嗗煙浜嬩欢鍗犱綅
- `AccountLockAutoUnlockPolicy` 鐨勫畾鏃?璋冨害钀藉湴绾︽潫瑙?`docs/ddd/scheduling-constraints.md`
- 鑻ュ悗缁笉鎷嗙嫭绔嬮鍩熸ā鍧楋紝鍒欓鍩熶唬鐮佺粺涓€钀藉埌 `cn.tigger.ddddomain.identity` 鍖呮牴锛屽簲鐢ㄥ眰缁熶竴钀藉埌 `cn.tigger.application.identity`
