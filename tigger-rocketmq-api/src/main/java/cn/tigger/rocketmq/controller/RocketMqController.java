package cn.tigger.rocketmq.controller;

import cn.tigger.rocketmq.domain.Message;
import cn.tigger.rocketmq.service.MQProducerService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author tigger
 * 2023/5/25 16:06
 **/
@Slf4j
@RequestMapping("/producer")
@AllArgsConstructor
@RestController
public class RocketMqController {

    private final MQProducerService producerService;

    @GetMapping("/send")
    public String send(Message message) {
        producerService.send(message);
        return "ok";
    }


}
