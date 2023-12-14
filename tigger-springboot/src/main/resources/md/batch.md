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

![img.png](img/img.png/../java/cn/tigger/boot/core/spring_batch/img.png)

# 疑惑问题
> 首先数据迁移大体上分为离线迁移和在线迁移两种方式，最终方案也要看具体的业务需求，这里举几个例子说明:
1.离线模式不改变表结构情况下，使用数据泵效率较高
2.在线模式可能需要从多表中抽取数据迁移，就可以使用专业etl工具，开源有Kettle
3.原数据源单表数据量过大，需要迁移至分库分表中，建议使用shardingsphere-proxy
4.最后数据迁移其实有三个阶段，存量数据迁移，增量数据迁移，数据检验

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
2. 如何做到续传(再上次的任务执行结果上再次进行)
    1) 
3. 如何做数据的校验

# 执行流程
steps.for{
    1.stepHandle.handleStep()
    2.AbstractStep.execute()
    3.open() (如果需要的话)
        1)doOpen()[1.初始化连接 2.查询sql的ResultSet,假设100条数据,chunk设置了每次10条]
        2)jumpToItem(),查看是否需要跳到指定的item(如果设置了currentItemCount参数)
    3.step对应的实现类的doExecute(), 如TaskletStep
        1)RepeatTemplate.iterate().executeInternal(), 走的是**StepContextRepeatCallback**
            1.(RepeatListener)listeners().forEach.open()
            2.while(runing){ // 注意!! 这里处理的数据是step设置的chunk数量,如果sql查询的书100个,则这个循环执行10次
                    // all happen in the same thread
                    1.(RepeatListener)listeners().forEach.before()// 这里可以干扰是否继续运行
                    2.getNextResult().callback.doInIteration(context).doInChunkContext()// 这是一个匿名内部类的实现
                        1)checkInterrupted() // 校验中断
                        // 这里对事物包装了一层提供事物开启和提交的功能,实际执行的是参数**ChunkTransactionCallback**的 doInTransaction()回调方法
                        2)TransactionTemplate.execute(TransactionCallback<T> action) = action.doInTransaction()
                            1.chunkListener.beforeChunk();
                            2.(ChunkOrientedTasklet)tasklet.execute
                                // ==重点模板方法流程==
                                1.inputs = chunkProvider.provide(contribution); // reader读取数据,读取到chunk.isEnd()结束
                                    // 这里又进入了RepeatTemplate.iterate().executeInternal(),走同样的while()循环,
                                    // 走的是**RepeatCallback**
                                    1.
                                2.chunkProcessor.process(contribution, inputs); // process处理数据writer写入数据
                                    1)转换数据transform(),包含监听器处理
                                    2)写数据write(), 包含监听器处理
                                3.chunkProvider.postProcess(contribution, inputs); // 
                        3)ChunkListener.afterChunk()
                        4)checkInterrupted()
                    3.(RepeatListener)listeners().forEach.after()
              }
    
    4.close()
}

# job如何选取进行任务循环调度

1. 获取最近的job-execution(lastExecution)
    1) 根据jobName和参数,获取jobInstance
    2) 根据jobInstance 获取 jobExecution
    3) jobExecution不为null,则查询设置stepExecution, 并 校验所有的stepExecution,如果是running || stopping || UNKNOWN, 则抛出异常
2. 创建createJobExecution
    1)  根据jobName和参数,获取job-instance,如果为null,则创建jobInstance
    2)  如果jobInstance不为null? 查询JobExecution列表,并校验, 1-如果是 RUNNING || STOPPING || UNKNOWN, 则抛出异常 2- Parameters>0 && 是COMPLETED || ABANDONED

job-instance
job-execution
job-step-execution
