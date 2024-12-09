1. 查询出所有的redis中的个人消息message, key: [uin]:messageRecord:[username]:[contactUserName], regex: *:messageRecord:*
2. 以redis数据作为数据源, message数据作为审计数据源, 进行数据对比, 找出数据库中缺失的数据, 进行补充到数据库
3. 群聊和私聊在数据库是分开存储, 所以需要分开处理