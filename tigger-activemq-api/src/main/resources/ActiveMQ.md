# 默认配置
1. concurrency线程数 对应 AsyncMessageListenerInvoker类

# 启动流程
启动类: DefaultLifecycleProcessor.start
1. AsyncMessageListenerInvoker.run