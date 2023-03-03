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

1. 如何做到续传(再上次的任务执行结果上再次进行)?