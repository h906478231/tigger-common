package cn.tigger.activemq.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author hu
 * 2023/3/18 18:07
 **/
@RestController
@RequestMapping("/jms")
@AllArgsConstructor
public class ActiveMqController {

    @Resource(name = "internalJmsMessagingTemplate")
    private final JmsTemplate template;


    @GetMapping("/ack")
    public ResponseEntity<String> testClientAck(@RequestParam(name = "msg") String msg) {

        template.convertAndSend("queue.testClientAck", msg);
        return ResponseEntity.ok("ok");
    }
}
