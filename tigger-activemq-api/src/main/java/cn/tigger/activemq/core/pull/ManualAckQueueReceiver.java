package cn.tigger.activemq.core.pull;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.Session;
import javax.jms.TextMessage;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 手动ack队列消费者
 *
 * @author tigger
 * 2022/11/5 17:31
 **/
@Slf4j
@Component
public class ManualAckQueueReceiver {

    private static final AtomicInteger ONE = new AtomicInteger();

    /**
     * 如果开启client 的ack机制
     * 1.只要是抛给mq的异常,则会重新尝试
     *
     * @param message message
     * @param session session
     * @throws JMSException ex
     */
    @JmsListener(destination = "queue.testAck", containerFactory = "internalJmsQueueListener", concurrency = "1")
    public void onMessage(final Message message, Session session) throws JMSException {
        ONE.incrementAndGet();
//        try {
        String body = ((TextMessage) message).getText();
        log.info("[receiver1] data: {}, thread: {}, class: {}", body, Thread.currentThread().getName(), Thread.currentThread().getId());
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("error: {}", ExceptionUtils.getStackTrace(e));
        }
        if (body.contains("error")) {
            session.recover();
            throw new JMSException("故意抛出的异常");
        }


    }

    @JmsListener(destination = "ActiveMQ.DLQ", containerFactory = "internalJmsQueueListener")
    public void onMessage2(final Message message) throws JMSException {
        String body = ((TextMessage) message).getText();
        log.info("[dql] data: {}, thread: {}, class: {}", body, Thread.currentThread().getName(), Thread.currentThread().getId());
    }
}
