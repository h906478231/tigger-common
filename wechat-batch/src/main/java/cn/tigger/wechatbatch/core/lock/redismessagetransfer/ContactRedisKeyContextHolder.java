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
public class ContactRedisKeyContextHolder {
    public static final Queue<String> queue = new ConcurrentLinkedQueue<>();
    public static ContactRedisKeyContextHolder INSTANCE = new ContactRedisKeyContextHolder();

    public static void putAll(List<String> messageKeys) {
        for (String messageKey : messageKeys) {
            queue.add(messageKey);
        }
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
