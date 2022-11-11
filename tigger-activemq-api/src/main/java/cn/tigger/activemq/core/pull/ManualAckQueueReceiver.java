package cn.tigger.activemq.core.pull;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import javax.jms.*;

/**
 * 手动ack队列消费者
 *
 * @author tigger
 * 2022/11/5 17:31
 **/
@Slf4j
@Component
public class ManualAckQueueReceiver {

    @SneakyThrows({Exception.class})
    @JmsListener(destination = "queue.qq.groupMessage", containerFactory = "jmsQueueAckListener")
    public void onMessage(final Message message , Session session) {
        try {
            String body = (String) ((MapMessage) message).getObject("msg");
            log.info("[receiver] data: {}", body);

            if (body.contains("error")){
                throw new JMSException("故意抛出的异常");
            }
            message.acknowledge();
        } catch (
                Exception e) {
            log.error("回调处理异常, e: {}", ExceptionUtils.getStackTrace(e));
        }finally {
            session.recover();
        }

    }
}
