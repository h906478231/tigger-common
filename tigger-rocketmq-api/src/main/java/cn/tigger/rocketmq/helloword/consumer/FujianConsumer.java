package cn.tigger.rocketmq.helloword.consumer;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author tigger
 * 2023/5/25 18:50
 **/
@Slf4j
@RocketMQMessageListener(consumerGroup = "fujian", topic = "pay",selectorExpression = "fujian.*")
@Component
public class FujianConsumer implements RocketMQListener<String> {

    private static final AtomicInteger ATOMIC_INTEGER = new AtomicInteger();


    @SneakyThrows(Exception.class)
    @Override
    public void onMessage(String message) {
        int i = ATOMIC_INTEGER.incrementAndGet();
        log.info("FujianConsumer receiver message: {}", message);
        if (i % 2 == 0) {
            Thread.sleep(5000);
        log.info("FujianConsumer thread end: {}", message);
        }
    }
}
