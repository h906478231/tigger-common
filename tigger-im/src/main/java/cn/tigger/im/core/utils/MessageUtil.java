package cn.tigger.im.core.utils;

import cn.tigger.im.enums.SessionType;
import cn.tigger.redis.api.RedisApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 消息处理工具
 *
 * @author tigger
 * 2023/6/24 16:19
 **/
@Component
public class MessageUtil {

    @Autowired
    private RedisApi redisApi;

    private static final String ROOM_MEMBER_OFFSET_LUA = "local value = redis.call('HGET', KEYS[1], ARGV[1]) if value then redis.call('HSET', KEYS[2], ARGV[2], value) end";

    private static final String FRIEND_UN_READ_MESSAGE_PREFIX_KEY = "friend_un_read_message";

    private static final String ROOM_MESSAGE_TOTAL_PREFIX_KEY = "room_message_total";
    private static final String ROOM_MEMBER_MESSAGE_OFFSET_KEY = "room_member_message_offset";

    public static String getFriendUnReadMessageKey(String userId) {
        return ROOM_MESSAGE_TOTAL_PREFIX_KEY.concat(":").concat(userId);
    }

    public static String getRoomMessageTotalKey() {
        return ROOM_MESSAGE_TOTAL_PREFIX_KEY;
    }

    public static String getRoomMemberMessageOffsetPrefixKey(String roomId) {
        return ROOM_MEMBER_MESSAGE_OFFSET_KEY.concat(":").concat(roomId);
    }


    /**
     * 接收到群消息处理
     *
     * @param roomId   群id
     * @param memberId 发送消息的群成员id
     */
    public void receiverRoomMessage(String roomId, String memberId) {
        // 1.添加群消息总数
        redisApi.hIncr(getRoomMessageTotalKey(), roomId, 1L);

        // 2.给当前发送者offset+1
        redisApi.hIncr(getRoomMemberMessageOffsetPrefixKey(roomId), memberId, 1L);

    }

    /**
     * 接收到群消息处理
     *
     * @param contactId   对象id
     * @param userId    发送消息的成员id
     * @param sessionType 会话类型
     */
    public void activeSession(Long contactId, Long userId, Integer sessionType) {
        SessionType type = SessionType.validCode(sessionType);
        switch (type) {
            case CHAT_ROOM:
                // 1.成员offset = 群消息总数
//                Object value = redisApi.hGet(getRoomMessageTotalKey(), contactId);
//                if (value != null) {
//                    redisApi.hSet(getRoomMemberMessageOffsetPrefixKey(contactId), userId, value);
//                }

                // 创建DefaultRedisScript对象
                DefaultRedisScript<Integer> redisScript = new DefaultRedisScript<>();
                redisScript.setScriptText(ROOM_MEMBER_OFFSET_LUA);
                redisScript.setResultType(Integer.class);
                // 定义键值参数
                List<String> keys = new ArrayList<>();
                keys.add(getRoomMessageTotalKey());
                keys.add(getRoomMemberMessageOffsetPrefixKey(contactId.toString()));
                redisApi.executeScript(redisScript, keys, contactId, userId);
                break;
            case FRIEND:
                redisApi.hDel(getFriendUnReadMessageKey(userId.toString()), contactId.toString());
                break;
            default:
                break;
        }


    }

//    public Map<> getAllMessageOffset() {
//
//        ReactiveHashCommands.HGetCommand hGetCommand = redisApi.hGetAll(getRoomMemberMessageOffsetPrefixKey(roomId));
//
//    }
}
