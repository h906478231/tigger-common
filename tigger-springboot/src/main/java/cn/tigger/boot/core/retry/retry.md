# 概念
> 有状态

> 无状态 
# 类介绍
1. RetryTemplate 组合了(backOffPolicy, retryPolicy, listeners)
2. RetryOperationsInterceptor 组合了(RetryTemplate, label, MethodInvocationRecoverer)
3. RetryState
# 注解解析
1. @Recover
   处理类: RecoverAnnotationRecoveryHandler (classifier, methods, target)
   final Map<Class<? extends Throwable>, Method> types = new HashMap<Class<? extends Throwable>, Method>();
    ```java
    1. 标注的recover方法的第一个参数必须是异常类,如果不是则methods里放的type就是null,而不是参数异常的类型
    2. 如果符合第一个参数是异常类,则会放入 types 的map 中保存起来, types 对应处理类的 classifier属性
    3. 再上面的基础上过滤返回值相同的,(比较当前代理的方法的返回值跟标注的recover注解的方法的返回值相同的放入filteredMethods中), 再重新设置methods
    ```
2. @Retryable
   1) value -> 指定哪些异常会进入重试
      include-> 包含 
      exclude -> 排除
   2) maxAttempts -> 指定最大重试次数
   3) listeners -> 指定监听器
   4) interceptor -> 指定重试拦截器bean, 否则使用默认的
   5) stateful -> 指定是否有状态
   6) backoff -> 
# 准备工作
1. 获取代理对象存入 Map<Object, Map<Method, MethodInterceptor>> delegates = new HashMap<Object, Map<Method, MethodInterceptor>>();
   
   1.1 根据方法的@Retryable注解,如果找不到则存入(MethodInterceptor)null
   1.2 寻找代理拦截器对象
        1)找拦截器interceptor 如果存在定义的拦截器,则存入自定义的拦截器
        2)不存在自定义的拦截器,则判断如果是有状态,则找状态拦截器 StatefulRetryOperationsInterceptor
        3)否则构建无状态拦截器 RetryOperationsInterceptor
   1.3 放入缓存delegates 的map
   
# 执行流程
1. 设定RetryCallback回调方法,后续执行实际业务方法,
      如果有recover方法则执行 this.retryOperations.execute(retryCallback, recoveryCallback),
      否则执行this.retryOperations.execute(retryCallback);
   1) 构建上下文类型(根据策略) 如SimpleRetryPolicy构建SimpleRetryContext
   2) 注册上下文
   3) 执行listeners的open方法(对上下文进行增强),返回false则抛出异常
      ````java
        // Give clients a chance to enhance the context...
        boolean running = doOpenInterceptors(retryCallback, context);
              
      ````
   4) 执行backOffPolicy的start()方法
      ```java
           // Get or Start the backoff context...
           BackOffContext backOffContext = null;
           Object resource = context.getAttribute("backOffContext");
           if (resource instanceof BackOffContext) {
           	backOffContext = (BackOffContext) resource;
           }
           if (backOffContext == null) {
           	backOffContext = backOffPolicy.start(context);
           	if (backOffContext != null) {
           		context.setAttribute("backOffContext", backOffContext);
           	}
           }
      ```
   5) while循环执行业务方法(判断条件 1.canRetry(根据不同策略返回不同)), 具体执行 `RetryCallback`的doWithRetry()方法
      1. 出现异常需要重试
         - 往上下文中记录最新的异常,并retry count++
         - 执行listeners的onError方法
         - 根据条件canRetry(已经count++过后的条件), 执行backOffPolicy.backOff()方法,这里执行的次数比重试次数少1
   6) 如果存在recover()兜底方法则执行 - handleRetryExhausted(), 
   7) 执行RetryPolicy的close()方法
   8) 执行listeners的close()方法
   9) 清除上下文缓存 - RetrySynchronizationManager.clear();