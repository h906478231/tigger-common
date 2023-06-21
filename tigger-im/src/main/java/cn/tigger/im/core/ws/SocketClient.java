package cn.tigger.im.core.ws;

import cn.hutool.extra.spring.SpringUtil;
import cn.tigger.im.core.ws.event.AbstractSocketEventData;
import cn.tigger.im.core.ws.event.ReceiverGroupMessageEventData;
import cn.tigger.im.core.ws.event.ReceiverMessageEventData;
import cn.tigger.im.service.GroupMemberService;
import com.alibaba.fastjson.JSON;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * sockt工具
 *
 * @author tigger
 * 2023/6/16 10:59
 **/
@Slf4j
public class SocketClient {

    private static final Map<Long, Map<String, SocketIOClient>> CLIENT_CONNECT_HOLDER = new ConcurrentHashMap<>();


    /**
     * 缓存客户端
     *
     * @param userId    用户id
     * @param sessionId 客户端会话id
     * @param client    客户端
     */
    public static void saveClient(Long userId, String sessionId, SocketIOClient client) {
        Map<String, SocketIOClient> clientMap = new HashMap<>();
        clientMap.put(sessionId, client);
        CLIENT_CONNECT_HOLDER.put(userId, clientMap);
    }

    public static void deleteSessionClientByUserId(Long userId, String sessionId) {
        CLIENT_CONNECT_HOLDER.getOrDefault(userId, new HashMap<>()).remove(sessionId);
    }

    public static Map<String, SocketIOClient> getUserClient(String userId) {
        return CLIENT_CONNECT_HOLDER.getOrDefault(userId, new HashMap<>());
    }


    public static <T extends AbstractSocketEventData> void emit(SocketEventType eventType, Long userId, T data) {
        CLIENT_CONNECT_HOLDER.getOrDefault(userId, new HashMap<>()).forEach((sessionId, client) -> {
            log.debug("推送socket消息，eventName: {}, userId: {}, data: {}", eventType, userId, data);
            client.sendEvent(eventType.getEventName(), JSON.toJSONString(data));
        });
    }

    public static void friendMessagePush(Long userId, Long friendId, Long senderSessionId, Long receiverSessionId, ReceiverMessageEventData data) {
        if (userId == null || friendId == null) {
            log.debug("[推送socket消息] 没有可推送的客户端id列表");
            return;
        }

        data.setSessionId(String.valueOf(senderSessionId));
        emit(SocketEventType.RECEIVE_FRIEND_MESSAGE, userId, data);
        data.setSessionId(String.valueOf(receiverSessionId));
        emit(SocketEventType.RECEIVE_FRIEND_MESSAGE, friendId, data);
    }

    /**
     * 群消息推送
     *
     * @param roomId 群i
     * @param data   数据
     */
    public static void roomMessagePush(Long roomId, ReceiverGroupMessageEventData data) {
        if (roomId == null) {
            log.warn("[推送socket消息] 群聊id为空 ");
            return;
        }
        // 查询群下存活的群成员id列表,跟在线客户端进行比较
        Set<Long> onlineClientSet = CLIENT_CONNECT_HOLDER.keySet();
        if (CollectionUtils.isEmpty(onlineClientSet)) {
            log.info("[推送socket消息] 没有可推送的客户端id列表 ");
            return;
        }
        GroupMemberService memberService = SpringUtil.getBean(GroupMemberService.class);
        memberService.listOnlineMemberIdByRoomId(roomId).forEach(memberId -> {
            if (onlineClientSet.contains(memberId)) {
                emit(SocketEventType.RECEIVE_GROUP_MESSAGE, memberId, data);
            }
        });
    }
}
