package cn.tigger.activemq.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.jms.pool.PooledConnectionFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jms.JmsProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.connection.CachingConnectionFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.support.QosSettings;
import org.springframework.jms.support.destination.DestinationResolver;

import javax.jms.DeliveryMode;
import javax.jms.Destination;

/**
 * @author limeizi
 * @date 2021/12/8 19:32
 */
@Slf4j
@Configuration
public class ActiveMqConfig {


    @Bean(name = "producerAmqConnectionFactory")
    @Primary
    public ActiveMQConnectionFactory producerAmqConnectionFactory(ActiveMqProperties properties) {
        PooledConnectionFactory pooledConnectionFactory = new PooledConnectionFactory();
        ActiveMQConnectionFactory item = new ActiveMQConnectionFactory();
        pooledConnectionFactory.setConnectionFactory(item);
        item.setBrokerURL(properties.getUrl());
        item.setUserName(properties.getUsername());
        item.setPassword(properties.getPassword());
        //关闭安全检查，并相信所有类
        item.setTrustAllPackages(true);
        //如果需要信任部分包则使用下面的配置
        return item;
    }

    @Bean
    public CachingConnectionFactory producerConnectionFactory(@Qualifier("producerAmqConnectionFactory") ActiveMQConnectionFactory producerAmqConnectionFactory) {
        CachingConnectionFactory item = new CachingConnectionFactory();
        item.setTargetConnectionFactory(producerAmqConnectionFactory);
        item.setSessionCacheSize(100);
        return item;
    }

    @Bean
    public ActiveMQConnectionFactory consumerAmqConnectionFactory(ActiveMqProperties properties) {
        ActiveMQConnectionFactory item = new ActiveMQConnectionFactory();
        item.setBrokerURL(properties.getUrl());
        item.setUserName(properties.getUsername());
        item.setPassword(properties.getPassword());
        item.setTrustAllPackages(true);
        return item;
    }

    @Bean
    public CachingConnectionFactory consumerConnectionFactory(@Qualifier("consumerAmqConnectionFactory") ActiveMQConnectionFactory consumerAmqConnectionFactory) {
        CachingConnectionFactory item = new CachingConnectionFactory();
        item.setTargetConnectionFactory(consumerAmqConnectionFactory);
        item.setSessionCacheSize(100);
        return item;
    }

    /**
     * Spring JmsTemplate 的消息生产者 定义JmsTemplate的Queue类型
     *
     * @param producerAmqConnectionFactory queue生产
     * @return JmsTemplate
     */
    @Bean(name = "amqJmsMessagingTemplate")
    public JmsTemplate amqJmsMessagingTemplate(@Qualifier("producerAmqConnectionFactory") ActiveMQConnectionFactory producerAmqConnectionFactory) {
        JmsTemplate item = new JmsTemplate();
        item.setConnectionFactory(producerAmqConnectionFactory);
        item.setPubSubDomain(false);
        QosSettings qosSettings = new QosSettings();
        qosSettings.setDeliveryMode(DeliveryMode.NON_PERSISTENT);
        item.setQosSettings(qosSettings);
        return item;
    }

    /**
     * Spring JmsTemplate 的消息生产者 定义JmsTemplate的Topic类型
     *
     * @param producerAmqConnectionFactory Topic生产
     * @return JmsTemplate
     */
    @Bean(name = "amqJmsTopicTemplate")
    public JmsTemplate jmsTopicTemplate(@Qualifier("producerAmqConnectionFactory") ActiveMQConnectionFactory producerAmqConnectionFactory) {
        JmsTemplate item = new JmsTemplate();
        item.setConnectionFactory(producerAmqConnectionFactory);
        item.setPubSubDomain(true);
        QosSettings qosSettings = new QosSettings();
        qosSettings.setDeliveryMode(DeliveryMode.NON_PERSISTENT);
        item.setQosSettings(qosSettings);
        return item;
    }


    /**
     * 队列接收
     *
     * @param consumerConnectionFactory queue消费工厂
     * @return DefaultJmsListenerContainerFactory
     */
    @Bean(name = "jmsQueueListener")
    public DefaultJmsListenerContainerFactory jmsQueueListener(@Qualifier("consumerConnectionFactory") CachingConnectionFactory consumerConnectionFactory) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        CachingConnectionFactory cachingConnectionFactory = new CachingConnectionFactory(consumerConnectionFactory);
        factory.setConnectionFactory(cachingConnectionFactory);
        //sessionTransacted 关闭事务提高消费者的性能，生产者开启事务提高性能
        factory.setSessionTransacted(false);
        //设置ACK为自动确认
        factory.setSessionAcknowledgeMode(JmsProperties.AcknowledgeMode.AUTO.getMode());
        //设置消费者数量
        factory.setConcurrency("5");
        DestinationResolver destinationResolver = (session, destinationName, pubSubDomain) -> {
            Destination destination = session.createQueue(destinationName);
            return destination;
        };
        factory.setDestinationResolver(destinationResolver);
        return factory;
    }

    /**
     * 主题接收
     *
     * @param consumerConnectionFactory topic消费工厂
     * @return DefaultJmsListenerContainerFactory
     */
    @Bean(name = "jmsTopicListener")
    public DefaultJmsListenerContainerFactory jmsTopicListenerConnectFactory(@Qualifier("consumerConnectionFactory") CachingConnectionFactory consumerConnectionFactory) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        CachingConnectionFactory cachingConnectionFactory = new CachingConnectionFactory(consumerConnectionFactory);
        factory.setConnectionFactory(cachingConnectionFactory);
        //订阅模式的消费者必须开自启动
        factory.setAutoStartup(true);
        //sessionTransacted 关闭事务提高消费者的性能，生产者开启事务提高性能
        factory.setSessionTransacted(false);
        //设置为订阅模式
        factory.setPubSubDomain(true);
        //设置ACK为自动确认
        factory.setSessionAcknowledgeMode(JmsProperties.AcknowledgeMode.AUTO.getMode());
        return factory;
    }

    /**
     * 队列手动ack接收
     *
     * @param consumerConnectionFactory queue消费工厂
     * @return DefaultJmsListenerContainerFactory
     */
    @Bean(name = "jmsQueueAckListener")
    public DefaultJmsListenerContainerFactory jmsQueueAckListener(@Qualifier("consumerConnectionFactory") CachingConnectionFactory consumerConnectionFactory) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        CachingConnectionFactory cachingConnectionFactory = new CachingConnectionFactory(consumerConnectionFactory);
        factory.setConnectionFactory(cachingConnectionFactory);
        //sessionTransacted 关闭事务提高消费者的性能，生产者开启事务提高性能
        factory.setSessionTransacted(false);
        //设置ACK为自动确认
        factory.setSessionAcknowledgeMode(JmsProperties.AcknowledgeMode.CLIENT.getMode());
        //设置消费者数量
//        factory.setConcurrency("5");
        factory.setConcurrency("1");
        DestinationResolver destinationResolver = (session, destinationName, pubSubDomain) -> {
            Destination destination = session.createQueue(destinationName);
            return destination;
        };
        factory.setDestinationResolver(destinationResolver);
        return factory;
    }

}
