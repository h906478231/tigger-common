package cn.tigger.activemq.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.ActiveMQPrefetchPolicy;
import org.apache.activemq.jms.pool.PooledConnectionFactory;
import org.apache.activemq.util.IdGenerator;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jms.JmsProperties;
import org.springframework.boot.autoconfigure.jms.activemq.ActiveMQProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.support.destination.DestinationResolver;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @author limeizi
 * @date 2021/12/8 19:32
 */
@Slf4j
@Configuration
public class ActiveMqConfig {

    @Bean
    public ActiveMQProperties activeMQProperties(){
        return new ActiveMQProperties();
    }
    /**
     * 生产者连接工厂配置
     *
     * @return ActiveMQConnectionFactory
     */
    @Primary
    @Bean(name = "internalProducerFactory")
    public ActiveMQConnectionFactory internalProducerFactory(@Qualifier("activeMQProperties") ActiveMQProperties properties) {
        ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory();
        connectionFactory.setBrokerURL(properties.getBrokerUrl());
        connectionFactory.setUserName(properties.getUser());
        connectionFactory.setPassword(properties.getPassword());
        //关闭安全检查，并相信所有类
        connectionFactory.setTrustAllPackages(true);
        //设置连接前缀
        connectionFactory.setConnectionIDPrefix("Convergence-Producer-Connection-" + IdGenerator.getHostName());
        connectionFactory.setClientIDPrefix("Convergence-Producer-Client-" + IdGenerator.getHostName());
        //设置异步发送
        connectionFactory.setUseAsyncSend(true);
        //设置异常监听器
        connectionFactory.setExceptionListener(t -> log.warn("InternalProducerFactory异常:{}", ExceptionUtils.getStackTrace(t)));
        //设置客户端内部异常处理
        connectionFactory.setClientInternalExceptionListener(exception -> log.warn("InternalProducerFactory客户端内部异常:{}", ExceptionUtils.getStackTrace(exception)));
        //设置线程池拒绝处理
        connectionFactory.setRejectedTaskHandler(new ThreadPoolExecutor.AbortPolicy());

        return connectionFactory;
    }

    /**
     * 生产者连接工厂池化配置
     *
     * @param internalProducerFactory internalProducerFactory
     * @return PooledConnectionFactory
     */
    @Bean("internalProducerPooledFactory")
    public PooledConnectionFactory internalProducerPooledFactory(@Qualifier("internalProducerFactory") ActiveMQConnectionFactory internalProducerFactory) {
        PooledConnectionFactory pooledConnectionFactory = new PooledConnectionFactory();
        pooledConnectionFactory.setConnectionFactory(internalProducerFactory);
        //异常重连
        pooledConnectionFactory.setReconnectOnException(true);
        //热加载
        pooledConnectionFactory.setCreateConnectionOnStartup(true);
        //在高吞吐的情况下，关闭匿名消费者
        pooledConnectionFactory.setUseAnonymousProducers(false);
        return pooledConnectionFactory;
    }

    /**
     * Spring JmsTemplate 的消息生产者 定义JmsTemplate的Queue类型
     *
     * @param internalProducerPooledFactory queue生产
     * @return JmsTemplate
     */
    @Bean(name = "internalJmsMessagingTemplate")
    public JmsTemplate internalJmsMessagingTemplate(@Qualifier("internalProducerPooledFactory") PooledConnectionFactory internalProducerPooledFactory) {
        JmsTemplate jmsTemplate = new JmsTemplate();
        jmsTemplate.setConnectionFactory(internalProducerPooledFactory);
        jmsTemplate.setPubSubDomain(false);
        //设置30分钟有效期
        long timeToLive = 30 * 60 * 1000L;
        jmsTemplate.setTimeToLive(timeToLive);
        //设置持久化
        jmsTemplate.setDeliveryPersistent(true);

        return jmsTemplate;
    }


    /**
     * 消费者连接工厂配置
     *
     * @return ActiveMQConnectionFactory
     */
    @Bean(name = "internalConsumerFactory")
    public ActiveMQConnectionFactory internalConsumerFactory(@Qualifier("activeMQProperties") ActiveMQProperties properties) {
        ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory();
        connectionFactory.setBrokerURL(properties.getBrokerUrl());
        connectionFactory.setUserName(properties.getUser());
        connectionFactory.setPassword(properties.getPassword());
        connectionFactory.setTrustAllPackages(true);
        connectionFactory.setConnectionIDPrefix("Convergence-Consumer-Connection-" + IdGenerator.getHostName());
        connectionFactory.setClientIDPrefix("Convergence-Consumer-Client-" + IdGenerator.getHostName());
        //设置预取策略
        ActiveMQPrefetchPolicy policy = new ActiveMQPrefetchPolicy();
        //设置点对点通信预取值为1，这样多consumer才能发挥作用
        policy.setQueuePrefetch(1);
        connectionFactory.setPrefetchPolicy(policy);
        //设置异常监听器
        connectionFactory.setExceptionListener(t -> log.warn("InternalConsumerFactory异常:{}", ExceptionUtils.getStackTrace(t)));
        //设置客户端内部异常处理
        connectionFactory.setClientInternalExceptionListener(exception -> log.warn("InternalConsumerFactory客户端内部异常:{}", ExceptionUtils.getStackTrace(exception)));
        //设置线程池拒绝处理
        connectionFactory.setRejectedTaskHandler(new ThreadPoolExecutor.AbortPolicy());

        return connectionFactory;
    }

    /**
     * 消费者连接工厂池化配置
     *
     * @param internalConsumerFactory internalConsumerFactory
     * @return PooledConnectionFactory
     */
    @Bean("internalConsumerPooledFactory")
    public PooledConnectionFactory internalConsumerPooledFactory(@Qualifier("internalConsumerFactory") ActiveMQConnectionFactory internalConsumerFactory) {
        PooledConnectionFactory pooledConnectionFactory = new PooledConnectionFactory();
        pooledConnectionFactory.setConnectionFactory(internalConsumerFactory);
        //异常重连
        pooledConnectionFactory.setReconnectOnException(true);
        //热加载
        pooledConnectionFactory.setCreateConnectionOnStartup(true);
        return pooledConnectionFactory;
    }

    /**
     * 队列接收
     *
     * @param internalConsumerPooledFactory queue消费工厂
     * @return DefaultJmsListenerContainerFactory
     */
    @Bean(name = "internalJmsQueueListener")
    public DefaultJmsListenerContainerFactory jmsQueueListener(@Qualifier("internalConsumerPooledFactory") PooledConnectionFactory internalConsumerPooledFactory, @Qualifier("customThreadPoolExecutor") ThreadPoolExecutor executor) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(internalConsumerPooledFactory);
        //sessionTransacted 关闭事务提高消费者的性能，生产者开启事务提高性能
        factory.setSessionTransacted(false);
        //设置ACK为自动确认
        factory.setSessionAcknowledgeMode(JmsProperties.AcknowledgeMode.CLIENT.getMode());
        //设置消费者数量
        factory.setTaskExecutor(executor);
        factory.setAutoStartup(true);
//        if (suffix == null) {
//            suffix = Strings.EMPTY;
//        }
        DestinationResolver destinationResolver = (session, destinationName, pubSubDomain) -> {
            assert session != null;
            return session.createQueue(destinationName /*+ suffix*/);
        };
        factory.setErrorHandler(t -> log.warn("内部通信消息队列异常:{}", ExceptionUtils.getStackTrace(t)));
        factory.setDestinationResolver(destinationResolver);
        return factory;
    }

    @Bean
    public ThreadPoolTaskExecutor customThreadPoolExecutor() {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(1);
        taskExecutor.setMaxPoolSize(1);
        taskExecutor.setQueueCapacity(10000);
        taskExecutor.initialize();
        return taskExecutor;
    }

}
