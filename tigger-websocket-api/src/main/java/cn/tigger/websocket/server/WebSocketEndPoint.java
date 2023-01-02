package cn.tigger.websocket.server;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author hu
 * 2022/12/29 16:44
 **/
@Slf4j
@Component
@ServerEndpoint(value = "/tigger/{id}")
public class WebSocketEndPoint {

    private static Map<String, Session> onlineUser = new ConcurrentHashMap<>();


    @OnOpen
    public void onOpen(Session session, @PathParam("id") String id) {
        if (onlineUser.get(id) != null) {
            return;
        }
        onlineUser.put(id, session);
        log.info("连接, 用户: {}, this: {}, session: {}", id, this, session);
    }

    @OnClose
    public void onClose(@PathParam("id") String id) {
        onlineUser.remove(id);
        log.info("关闭, 用户: {}", id);
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("消息: {}", message);
        try {
            for (Session user : onlineUser.values()) {
                if (user == session) {
                    // 不回复自己
//                    continue;
                }
                user.getBasicRemote().sendText(message);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
