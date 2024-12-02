# model
1. endpoint
2. DefaultMessageListenerContainer
3. DefaultJmsListenerContainerFactory -> AbstractJmsListenerContainerFactory<DefaultMessageListenerContainer>
4. 根据concurrent配置的AsyncMessageListenerInvoker, 一个线程一个
# 默认配置

1. concurrency线程数 对应 AsyncMessageListenerInvoker类,注意:
   这里是对每一个consumer的线程数,如果有两个consumer注册,则每个consumer的线程数都为该配置的线程数量

# 主要类说明

```markdown
1. JmsListenerAnnotationBeanPostProcessor bean后置处理入口bean,实例化和初始化分别不同处理, 用于扫描@JmsListener注解的BEAN
1. DefaultMessageListenerContainer.AsyncMessageListenerInvoker - 一个线程对应一个,且对应一个consumer
   1.session 绘画
   2.consumer 消费者
   3.currentReceiveThread - 当前西安城
2. MessageDispatch - 包装消息类
   1.message
   2.destination
   3.redeliveryCounter
   4.deliverySequenceId
   5.consumer 等等..
```

# 启动流程

启动类: DefaultLifecycleProcessor.start

1. AsyncMessageListenerInvoker.run
2. AsyncMessageListenerInvoker(Runnable).executeOngoingLoop() - > 启用线程
3. AsyncMessageListenerInvoker.invokeListener() -> 执行线程loop的方法循环调用监听者的接收方法

```markdown
1. 记录当前接收消息的线程
2. 初始化资源(if need)
   1)是否缓存连接 - CACHE_CONNECTION
   2)缓存session - CACHE_SESSION, 注意: 这边有连接connect和session两个概念, 一个connect对应一个invoker也就是一个线程,对应多个session
   3)缓存消费者 - CACHE_CONSUMER
3. 接收并执行
```

4. 接收消息并处理

```markdown
1. **如果有事物**则包裹事务进行处理,并执行
2. Message message = receiveMessage(consumerToUse); -> 接收消息 // 这是执行外部类的父类的方法, 成员内部类,是可以直接访问外部类的字段和方法的
    1) this.sendPullCommand(0L); - async发送一个pull请求包
    2) MessageDispatch md = this.dequeue(-1L); - 这里循环从LinkedList中取出Message类的包装类MessageDispatch类
       1.如果取出的消息不为空
       1)判断是否过期消息??? 何为过期消息
    3) beforeMessageIsConsumed
    4) afterMessageIsConsumed
       5)return createActiveMQMessage(md);
3. messageReceived(invoker, sessionToUse); - 这里判断是否需要扩新的线程,条件是this.scheduledInvokers.size() <
   this.maxConcurrentConsumers &&
   getIdleInvokerCount() < this.idleConsumerLimit
4. doExecuteListener(sessionToUse, message); 执行监听方法处理
   1)如果手动ack, 实际上是立马执行acknowledgeCallback.execute()的回调方法
```

# 特性

## 手动ack（客户端ack） , 设置容器工厂的sessionack模式为CLIENT
## 确认时机:
1. 自动ack: 则在客户端收到消息后就会确认
2. 手动ack: 在代码执行完后调用message.acknowledge()进行消息确认, `tip`: 如果执行时间太长,则服务器会断开链接,这个时候再进行ack,则会失败处理
## 是否会重试:
1. 手动ack: 代码执行抛出异常后, 会调用session.recover进行重试
2. 自动ack: 代码执行抛出异常后, 不会进行重试
1.将会在执行完定义的方法后,代码会调用message.acknowledge()进行确认回调
## 断电关机:
1. 手动ack: broker不会将休息丢掉, 因为没有收到客户端的ack回调
2. 自动ack: broker将消息推出后就ack了, 消息就被标记为已处理



# 动态线程池
注册断点 JmsListenerEndpointRegistrar

