package cn.tigger.im.core.ws;

import cn.tigger.im.core.ws.event.AbstractSocketEventData;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * sockt工具
 *
 * @author tigger
 * 2023/6/16 10:59
 **/
@Slf4j
public class SocketClient {

    private static final Map<String, Map<String, SocketIOClient>> CLIENT_CONNECT_HOLDER = new ConcurrentHashMap<>();


    /**
     * 缓存客户端
     *
     * @param userId    用户id
     * @param sessionId 客户端会话id
     * @param client    客户端
     */
    public static void saveClient(String userId, String sessionId, SocketIOClient client) {
        Map<String, SocketIOClient> clientMap = new HashMap<>();
        clientMap.put(sessionId, client);
        CLIENT_CONNECT_HOLDER.put(userId, clientMap);
    }

    public static void deleteSessionClientByUserId(String userId, String sessionId) {
        CLIENT_CONNECT_HOLDER.getOrDefault(userId, new HashMap<>()).remove(sessionId);
    }

    public static Map<String, SocketIOClient> getUserClient(String userId) {
        return CLIENT_CONNECT_HOLDER.getOrDefault(userId, new HashMap<>());
    }


    public static <T extends AbstractSocketEventData> void emit(String eventName, String userId, T data) {
        CLIENT_CONNECT_HOLDER.getOrDefault(userId, new HashMap<>()).forEach((sessionId, client) -> {
            log.debug("推送socket消息，eventName: {}, userId: {}, data: {}", eventName, userId, data);
            client.sendEvent(eventName, data);
        });
    }

    public static <T extends AbstractSocketEventData> void emit(String eventName, List<String> userIds, T data) {
        if (userIds == null || userIds.isEmpty()) {
            log.debug("推送socket消息，没有可推送的客户端id列表");
            return;
        }
        userIds.forEach(userId -> emit(eventName, userId, data));
    }
}
