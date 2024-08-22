1. 分表如何审计
2. 审计的内容: 缺少, 字段不同, 数据重复?






# 步骤
1. 查询工单mysql数据, 500条每次
2. 根据上游数据根据唯一id进行查询[同步数据源]的数据, 比如工单表,使用网点id+工单id作为es的唯一文档id, 从es中根据条件查询数据
2. 使用javers进行mysql和es数据源查询出来的数据对比, 1)数据缺失 - 新增数据 2)数据字段不同 - 修改数据 3)数据重复 - 删除数据



分片如何处理:
总数据量为100W, 两台机器, 那分片数量就是2,每台机器预计各处理50W的数据
分片流程(mysql的offset, limit为例子)
1. 第一台机器从[0, fetchSize],开始处理, 第二台机器从[50W, fetchSize]开始处理
2. 根据用户的步长[userMigrateStep], 第一台机器需要处理[0, 50W]的数据, 第一次处理的数据是 [0*userMigrateStep, userMigrateStep], 第二次处理的数据应该是[1*userMigrateStep, userMigrateStep]





分页策略
1. page limit 分页
2. 游标分页
    1.需要存在递增的逻辑主键id



# 使用步骤
1. 创建一个XXXConfig类, 定义Job类
2. 分别定义业务需要的 read, process, write 相关的实现类, 可自行实现, 也可使用现成的实现类, 如: ![img.png](img.png) 
3. 