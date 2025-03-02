package cn.tigger.wechatbatch.core.lock.redismessagetransfer;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 *
 * @author tigger
 * 2024/9/19 17:51
 **/
@Data
@NoArgsConstructor
public class ChatRoomRedisKeyContextHolder {
    public static final Queue<String> queue = new ConcurrentLinkedQueue<>();
    public static ChatRoomRedisKeyContextHolder INSTANCE = new ChatRoomRedisKeyContextHolder();

    public static void putAll(List<String> messageKeys) {
        queue.addAll(messageKeys);
    }

    public static void put(String messageKey) {
        queue.add(messageKey);
    }

    public static String getAndRemove() {
        return queue.remove();
    }

    public static void clearAll() {
        queue.clear();
    }

    public static boolean isEmpty() {
        return queue.isEmpty();
    }
    public static int size() {
        return queue.size();
    }


}
