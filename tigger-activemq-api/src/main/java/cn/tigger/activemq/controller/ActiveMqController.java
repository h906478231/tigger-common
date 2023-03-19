package cn.tigger.activemq.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.jms.core.JmsMessagingTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author hu
 * 2023/3/18 18:07
 **/
@RestController
@RequestMapping("/jms")
@AllArgsConstructor
public class ActiveMqController {

    private final JmsMessagingTemplate messagingTemplate;


    @PostMapping("/ack")
    public ResponseEntity<String> testAck(@RequestBody String msg) {

        messagingTemplate.convertAndSend("queue.testAck",msg);
        return ResponseEntity.ok("ok");
    }
}
