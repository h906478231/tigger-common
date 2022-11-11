package cn.tigger.activemq.core.pull;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import javax.jms.MapMessage;
import javax.jms.Message;

/**
 * 群消息消费
 *
 * @author tigger
 * 2022/8/5 18:28
 **/
@Slf4j
@Component
public class QueueGroupMessageReceiver {


//    @JmsListener(destination = "queue.qq.groupMessage", containerFactory = "jmsQueueListener")
//    public void onMessage(final Message message) {
//        try {
//            String body = (String) ((MapMessage) message).getObject("msg");
//
//        } catch (
//                Exception e) {
//            log.error("[QQ消息] 群消息回调处理异常, e: {}", ExceptionUtils.getStackTrace(e));
//        }
//
//    }

}