# 主要实现
1. 分库分表
2. 主从读写分离

# 分片的实现 1.客户端分片(sharding-jdbc)

# 面临的问题
1. 如何搞笑的对多数据库进行高效的治理
2. 如何进行跨节点的关联查询
3. 如何实现跨节点的分页和排序
4. 如何生成全局唯一主键
5. 事务一致
6. 数据迁移


# 常见问题
1. 整合sharding多数据源导致mybatisPlus自动配置错误
   1)mybatisPlus自动生效的原因是只能存在一个数据源DataSource.class类型
   解决办法: 
      1.删除业务上自己注入到Spring容器的数据源(@Bean或者@import等不仅局限于次方法注入的Bean)
      2.

# 数据源加载配置
1. 获取数据源names| name
2. 


# 1.四种策略讲解

1. 标准分片策略 standard
1. 标准分片策略 complex
1. 标准分片策略 hint
1. 行表达式分片策略 inline
   ```java
   
   ```
1. 标准分片策略 none