# 实际数据迁移
1. 7个字段 ,原始数据14.5W,迁移数据37.2W, 用时: 3m53s
2. 7个字段 ,原始数据51.7w,迁移数据74.4W, 用时: 8m9s

# 支持的功能

1. 重试
2. 指定批量数据处理

# 主要的抽象接口类

## 实现类

1. SimpleJobLauncher(jobRepository, taskExecutor) job执行器
1. ChunkOrientedTasklet 执行入口类
2. ChunkProvider
3. ChunkProcessor

## 接口

1. Job(name, steps, jobRepository, listener, stepHandler)
2. Step(name, jobRepository, transactionManager)
1. ItemReader
2. ItemProcessor
3. ItemWriter

![img.png](img.png)

# 疑惑问题

1. 如何启动job任务?
    1) 容器启动自动执行,设置yml文件的spring.batch.enabled = true(默认是true)
       ```java
        1.默认会导入一个springrunner的bean -> JobLauncherApplicationRunner,会默认开启所有容器中存在的任务Job任务
        2.可以通过指定names来启动特定的JOB,多个job用逗号分隔, (支持匹配模式) 
        ```
    2) 指定执行特定JOB任务
        ```java
        1.jobLauncher.run(job, parameters)
        ```
1. 如何做到续传(再上次的任务执行结果上再次进行)?
2.