package cn.tigger.rocketmq.service;

import cn.tigger.rocketmq.controller.RocketMqController;
import cn.tigger.rocketmq.domain.Message;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author tigger
 * 2023/5/25 15:52
 **/
@Slf4j
@Component
public class MQProducerService {

    @Autowired
    private RocketMQTemplate template;

    private static final String DEFUALT_TOPIC = "TIGGER";

    /**
     * 普通发送（这里的参数对象User可以随意定义，可以发送个对象，也可以是字符串等）
     */
    public void send(Message message) {
        boolean b = message.getTag() == null || message.getTag().length() == 0;
        template.convertAndSend(message.getTopic() +  (b? "" : ":" + message.getTag()), message.getMsg());
//        rocketMQTemplate.send(topic + ":tag1", MessageBuilder.withPayload(user).build()); // 等价于上面一行
    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    private class User {
        private String name;
        private Integer age;

    }
}
