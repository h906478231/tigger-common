package cn.tigger.activemq.core.pull;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import javax.jms.JMSException;
import javax.jms.Message;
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
public class ChangeThreadQueueReceiver {

    /**
     * 如果开启client 的ack机制
     * 1.只要是抛给mq的异常,则会重新尝试
     *
     * @param message message
     * @throws JMSException ex
     */
    @JmsListener(destination = "queue.changeThread",
            containerFactory = "internalJmsQueueListener")
    public void onMessage(final Message message) throws JMSException {
        String body = ((TextMessage) message).getText();
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            log.error("Thread.sleep()");
        }

        log.info("[queue.changeThread] thread: {}, class: {}", Thread.currentThread().getName(), Thread.currentThread().getId());
    }

}
