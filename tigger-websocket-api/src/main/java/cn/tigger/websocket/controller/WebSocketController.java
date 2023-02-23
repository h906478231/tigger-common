package cn.tigger.websocket.controller;

import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebSocketController {

//    @Autowired
//    private SimpMessageSendingOperations messagingTemplate;

//
//    @MessageMapping("/message")
//    @SendToUser("/queue/reply")
//    public String processMessageFromClient(
//            @Payload String message,
//            Principal principal) throws Exception {
//        return new ObjectMapper().readValue(message, Map.class).get("name").toString();
//    }
//
//    @MessageExceptionHandler
//    @SendToUser("/queue/errors")
//    public String handleException(Throwable exception) {
//        return exception.getMessage();
//    }
}