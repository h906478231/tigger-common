1. 根据在家sqlSessionFactory,然后依赖dataSource ,然后去创建并初始化 DruidDataSource, 执行自定义的 init()方法,初始化完后放入spring容器


常用参数
1. druid.stat.logSlowSql 记录慢查询sql
1. druid.stat.slowSqlLogLevel 慢sql查询日志等级