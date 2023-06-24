package cn.tigger.im.core.utils;

import cn.tigger.redis.api.RedisApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.ReactiveHashCommands;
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


    private static final String ROOM_MESSAGE_TOTAL_PREFIX_KEY = "room_message_total";
    private static final String ROOM_MEMBER_MESSAGE_OFFSET_KEY = "room_member_message_offset";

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
        redisApi.hIncr(getRoomMemberMessageOffsetPrefixKey(roomId), roomId, 1L);

    }

    /**
     * 接收到群消息处理
     *
     * @param roomId   群id
     * @param memberId 发送消息的群成员id
     */
    public void activeSession(String roomId, String memberId) {
        // 1.成员offset = 群消息总数
        Object value = redisApi.hGet(getRoomMessageTotalKey(), roomId);
        if (value != null) {
            redisApi.hSet(getRoomMemberMessageOffsetPrefixKey(roomId), memberId, value);
        }
//        // 定义Lua脚本
//        String luaScript = "local value = redis.call('HGET', KEYS[1], ARGV[1])\n" +
//                "redis.call('HSET', KEYS[2], ARGV[2], value)";
//
//        // 创建DefaultRedisScript对象
//        DefaultRedisScript<Integer> redisScript = new DefaultRedisScript<>();
//        redisScript.setScriptText(luaScript);
//        redisScript.setResultType(Integer.class);
//        // 定义键值参数
//        List<String> keys = new ArrayList<>();
//        keys.add(getRoomMessageTotalKey());
//        keys.add(getRoomMemberMessageOffsetPrefixKey(roomId));
//        redisApi.executeScript(redisScript, keys, roomId, memberId);
    }

//    public Map<> getAllMessageOffset() {
//
//        ReactiveHashCommands.HGetCommand hGetCommand = redisApi.hGetAll(getRoomMemberMessageOffsetPrefixKey(roomId));
//
//    }
}
