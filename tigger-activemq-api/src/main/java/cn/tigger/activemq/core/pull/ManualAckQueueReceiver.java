//package cn.tigger.activemq.core.pull;
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.jms.annotation.JmsListener;
//import org.springframework.stereotype.Component;
//
//import javax.jms.JMSException;
//import javax.jms.Message;
//import javax.jms.TextMessage;
//import java.util.concurrent.atomic.AtomicInteger;
//
///**
// * 手动ack队列消费者
// *
// * @author tigger
// * 2022/11/5 17:31
// **/
//@Slf4j
//@Component
//public class ManualAckQueueReceiver {
//
//    private static final AtomicInteger ONE = new AtomicInteger();
//
//    /**
//     * 如果开启client 的ack机制
//     * 1.只要是抛给mq的异常,则会重新尝试
//     *
//     * @param message message
//     * @throws JMSException ex
//     */
//    @JmsListener(destination = "queue.testClientAck",
//            containerFactory = "internalJmsQueueListener",
//            concurrency = "2")
//    public void onMessage(final Message message) throws JMSException {
//        ONE.incrementAndGet();
////        try {
//        String body = ((TextMessage) message).getText();
//        log.info("[queue.testClientAck] data: {}, thread: {}, class: {}", body, Thread.currentThread().getName(), Thread.currentThread().getId());
//        log.info("[queue.testClientAck] begin sleep");
//
//        try {
//            Thread.sleep(10000L);
//        } catch (InterruptedException e) {
//            log.error("Thread.sleep()");
//        }
//
//        // 测试抛出异常是否重试
//        log.info("10/0", 10 / 0);
//        log.info("[queue.testClientAck] end sleep");
//    }
//
//    @JmsListener(destination = "ActiveMQ.DLQ", containerFactory = "internalJmsQueueListener")
//    public void onMessage2(final Message message) throws JMSException {
//        String body = ((TextMessage) message).getText();
//        log.info("[dql-testClientAck] data: {}, thread: {}, class: {}", body, Thread.currentThread().getName(), Thread.currentThread().getId());
//        log.info("10/0", 10 / 0);
//    }
//}
