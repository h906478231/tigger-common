package cn.tigger.im.core.ws;

import cn.tigger.im.core.utils.MessageUtil;
import cn.tigger.im.core.ws.event.req.ClearUnReadEventData;
import cn.tigger.im.core.ws.event.req.ReadMessageEventData;
import com.corundumstudio.socketio.AckRequest;
import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.annotation.OnConnect;
import com.corundumstudio.socketio.annotation.OnDisconnect;
import com.corundumstudio.socketio.annotation.OnEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.Map;

/**
 * socket 接收处理类
 *
 * @author tigger
 */
@Slf4j
@Component
@AllArgsConstructor
public class SocketIOHandler {
    private static final String USER_ID = "userId";

    private final SocketService service;


    /**
     * 客户端连接的时候触发，前端js触发：socket = io.connect("http://[IP]:[PORT]");
     *
     * @param client 客户端对象
     */
    @OnConnect
    public void onConnect(SocketIOClient client) {
        String userId = client.getHandshakeData().getSingleUrlParam(USER_ID);
        String sessionId = client.getSessionId().toString();
        SocketClient.saveClient(Long.valueOf(userId), sessionId, client);
        log.info("连接建立成功, userId: {}, sessionId: {}", userId, sessionId);
    }

    /**
     * 客户端关闭连接时触发：前端js触发：socket.disconnect();
     *
     * @param client 客户端对象
     */
    @OnDisconnect
    public void onDisconnect(SocketIOClient client) {
        String userId = client.getHandshakeData().getSingleUrlParam("userId");
        String sessionId = client.getSessionId().toString();
        SocketClient.deleteSessionClientByUserId(Long.valueOf(userId), sessionId);
        log.info("连接关闭成功, userId: {}, sessionId: {}", userId, sessionId);
    }

    /**
     * 自定义消息事件，客户端js触发:socket.emit('messageevent', {msgContent: msg});时触发该方法
     * 前端js的 socket.emit("事件名","参数数据")方法，是触发后端自定义消息事件的时候使用的
     * 前端js的 socket.on("事件名",匿名函数(服务器向客户端发送的数据))为监听服务器端的事件
     *
     * @param client     客户端对象
     * @param ackRequest 消息确认对象
     * @param message    客户端发送的消息
     */
    @OnEvent("chatEvent")
    public void eventHandle(SocketIOClient client, AckRequest ackRequest, Object message) {
//        log.info("收到chatEvent事件，sessionId: {}, message:{}", client.getSessionId(), message);
//        Map<String, SocketIOClient> userClient = SocketClient.getUserClient("79");
//        Iterator<Map.Entry<String, SocketIOClient>> iterator = userClient.entrySet().iterator();
//        while (iterator.hasNext()) {
//            Map.Entry<String, SocketIOClient> next = iterator.next();
//            next.getValue().sendEvent("chatEvent", message);
//        }
    }

    @OnEvent("readMessage")
    public void readMessage(SocketIOClient client, AckRequest ackRequest, ReadMessageEventData data) {
        log.debug("收到readMessage事件，sessionId: {}, message:{}", client.getSessionId(), data);
        service.readMessage(data);
    }

    /**
     * 清楚会话未读数
     * {
     * 群聊：
     * 1. 将对当前联系人的消息索引更新为消息总数
     * 联系人：
     * 1. 直接删除未读数
     * }
     */
    @OnEvent("clearMessageUnread")
    public void clearMessageUnread(SocketIOClient client, AckRequest ackRequest, ClearUnReadEventData data) {
        log.debug("收到clearMessageUnread事件，sessionId: {}, message:{}", client.getSessionId(), data);
        service.clearMessageUnread(data);
    }
}
