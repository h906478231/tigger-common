package cn.tigger.im.core.ws;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import cn.tigger.im.core.build.MessageBuilder;
import cn.tigger.im.core.ws.event.res.AbstractSocketEventData;
import cn.tigger.im.core.ws.event.res.AddFriendReqEventData;
import cn.tigger.im.core.ws.event.res.ReceiverGroupMessageEventData;
import cn.tigger.im.core.ws.event.res.ReceiverMessageEventData;
import cn.tigger.im.entity.Message;
import cn.tigger.im.entity.RequestFriendRecord;
import cn.tigger.im.entity.Session;
import cn.tigger.im.service.GroupMemberService;
import com.alibaba.fastjson.JSON;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.HashMap;
import java.util.List;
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
            log.debug("推送socket消息，eventName: {}, userId: {}, data: {}", eventType, userId, JSONUtil.toJsonStr(data));
            client.sendEvent(eventType.getEventName(), JSON.toJSONString(data));
        });
    }

    /**
     * 好友消息推送
     *
     * @param userId            用户id
     * @param friendId          好友id
     * @param senderSessionId   发送人会话id
     * @param receiverSessionId 好友会话id
     * @param data              数据data
     */
    public static void friendMessagePush(Long userId, Long friendId, Long senderSessionId, Long receiverSessionId, ReceiverMessageEventData data) {
        if ((userId == null || senderSessionId == null) && (friendId == null || receiverSessionId == null)) {
            log.debug("[推送socket消息] 没有可推送的客户端id列表");
            return;
        }
        if (userId != null && senderSessionId != null) {
            data.setSessionId(String.valueOf(senderSessionId));
            emit(SocketEventType.PUSH_SESSION_MESSAGE, userId, data);
        }
        if (friendId != null && receiverSessionId != null) {
            data.setSessionId(String.valueOf(receiverSessionId));
            emit(SocketEventType.PUSH_SESSION_MESSAGE, friendId, data);
        }
    }

    /**
     * 群消息推送
     *
     * @param roomId 群id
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
                emit(SocketEventType.PUSH_SESSION_MESSAGE, memberId, data);
            }
        });
    }


    /**
     * 加粉请求推送
     *
     * @param contactId           联系人id
     * @param requestFriendRecord 请求req记录
     */
    public static void addFriendRequestPush(String contactId, RequestFriendRecord requestFriendRecord) {
        AddFriendReqEventData addFriendReqEventData = new AddFriendReqEventData();
        addFriendReqEventData.setId(requestFriendRecord.getId());
        addFriendReqEventData.setContactId(requestFriendRecord.getUserId());
        addFriendReqEventData.setAvatar(requestFriendRecord.getAvatar());
        addFriendReqEventData.setStatus(requestFriendRecord.getStatus());
        addFriendReqEventData.setVerifiy(requestFriendRecord.getVerifiy());
        addFriendReqEventData.setCreateTime(requestFriendRecord.getCreateTime().getTime() / 1000L);
        emit(SocketEventType.PUSH_ADD_FRIEND_REQ, Long.valueOf(contactId), addFriendReqEventData);
    }

    /**
     * 同意好友结果推送
     *
     * @param userId   同意的用户id
     * @param friendId 好友id
     * @param sessions 会话列表
     */
    public static void agreeAddFriendPush(Long userId, Long friendId, List<Session> sessions) {
        agreeAddFriendHelloPush(userId, friendId, sessions);


    }

    /**
     * 推送加好友通过消息
     *
     * @param userId   用户id
     * @param friendId 好友id
     * @param sessions 会话列表
     */
    public static void agreeAddFriendHelloPush(Long userId, Long friendId, List<Session> sessions) {
        Long senderSessionId = userId.equals(sessions.get(0).getId()) ? sessions.get(0).getId() : sessions.get(1).getId();
        Long receiverSessionId = userId.equals(sessions.get(0).getId()) ? sessions.get(1).getId() : sessions.get(0).getId();


        Message message = MessageBuilder.builder().agreeAddFriendMessage(userId, senderSessionId).build();
        message.insert();
        ReceiverMessageEventData receiverMessageEventData = new ReceiverMessageEventData();
        BeanUtil.copyProperties(message, receiverMessageEventData);
        receiverMessageEventData.setSendTime(message.getCreateTime().getTime() / 1000L);
        receiverMessageEventData.setMsgId(message.getId().toString());
        friendMessagePush(userId, friendId, senderSessionId, receiverSessionId, receiverMessageEventData);
    }
}
