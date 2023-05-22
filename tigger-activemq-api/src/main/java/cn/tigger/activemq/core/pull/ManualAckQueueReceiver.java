package cn.tigger.activemq.core.pull;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.jms.*;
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
    private static final AtomicInteger TOW = new AtomicInteger();

    /**
     * 如果开启client 的ack机制
     * 1.只要是抛给mq的异常,则会重新尝试
     *
     * @param message
     * @param session
     * @throws JMSException
     */
    @Transactional
    @JmsListener(destination = "queue.testAck", containerFactory = "jmsListenerContainerFactory")
    public void onMessage1(final Message message, Session session) throws JMSException {
        ONE.incrementAndGet();
//        try {
        String body = ((TextMessage) message).getText();
        log.info("[receiver1] data: {}, thread: {}, class: {}", body, Thread.currentThread().getName(),Thread.currentThread().getId());
//        message.acknowledge();
//        try {
//            Thread.sleep(3000);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
        if (body.contains("error")) {
            throw new JMSException("故意抛出的异常");
        }
//        } catch (Exception e) {
//            log.error("回调处理异常, e: {}", ExceptionUtils.getStackTrace(e));
//            session.recover();
//        }

    }
    @Transactional
    @JmsListener(destination = "queue.testAck", containerFactory = "jmsListenerContainerFactory")
    public void onMessage2(final Message message, Session session) throws JMSException {
        TOW.incrementAndGet();
//        try {
        String body = ((TextMessage) message).getText();
        log.info("[receiver2] data: {}, thread: {}, class: {}", body, Thread.currentThread().getName(),Thread.currentThread().getId());
//        try {
//            Thread.sleep(3000);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
        if (body.contains("error")) {
            throw new JMSException("故意抛出的异常");
        }
//        } catch (Exception e) {
//            log.error("回调处理异常, e: {}", ExceptionUtils.getStackTrace(e));
//            session.recover();
//        }

    }
}
