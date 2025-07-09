package cn.tigger.activemq.controller;

import cn.hutool.extra.spring.SpringUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/changeThread")
    public ResponseEntity<String> changeThread(@RequestBody ChangeThreadDTO changeThreadDTO) {

        ThreadPoolTaskExecutor executor = SpringUtil.getBean("customThreadPoolExecutor", ThreadPoolTaskExecutor.class);
        executor.setCorePoolSize(changeThreadDTO.getMaxSize());
        executor.setMaxPoolSize(changeThreadDTO.getMaxSize());
        executor.initialize();
        return ResponseEntity.ok("ok");
    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangeThreadDTO{

        private Integer maxSize;

    }
}
