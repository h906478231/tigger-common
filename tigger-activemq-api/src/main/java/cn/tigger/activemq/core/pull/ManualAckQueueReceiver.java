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

    /**
     * 如果开启client 的ack机制
     * 1.只要是抛给mq的异常,则会重新尝试
     * @param message
     * @param session
     * @throws JMSException
     */
    @JmsListener(destination = "queue.testAck")
    public void onMessage(final Message message, Session session) throws JMSException {
//        try {
            String body = ((TextMessage) message).getText();
            log.info("[receiver] data: {}", body);
            message.acknowledge();

            if (body.contains("error")) {
                throw new JMSException("故意抛出的异常");
            }
//        } catch (Exception e) {
//            log.error("回调处理异常, e: {}", ExceptionUtils.getStackTrace(e));
//            session.recover();
//        }

    }
}
