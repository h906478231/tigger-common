package cn.tigger.rocketmq.helloword.consumer;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/**
 * @author tigger
 * 2023/5/25 18:50
 **/
@Slf4j
@RocketMQMessageListener(consumerGroup = "jiangxi", topic = "pay", selectorExpression = "jiangxi.*")
@Component
public class JiangxiConsumer implements RocketMQListener<String> {


    @Override
    public void onMessage(String message) {
        log.info("JiangxiConsumer receiver message: {}", message);
    }
}
