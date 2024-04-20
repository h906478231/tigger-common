package cn.tigger.batchjob.core.dataaudit.biz.order.context;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据审计上下文
 * @author tigger
 * 2024/3/27 14:16
 **/
@Data
@NoArgsConstructor
public class DataCheckContextHolder {

    public static DataCheckContextHolder INSTANCE = new DataCheckContextHolder();

    /**
     * 单次处理的数据大小
     */
    private static final int BATCH_SIZE = 500;


    /**
     * 存放当前分片开始的Id
     */
    public static final Map<Integer, Long> startIdContext = new ConcurrentHashMap<>();

    /**
     * 存放当前分片结束的Id
     */
    public static final Map<Integer, Long> endIdContext = new ConcurrentHashMap<>();
    public static final Map<Integer, Long> offsetContext = new ConcurrentHashMap<>();
    public static final Map<Integer, Long> limitContext = new ConcurrentHashMap<>();

    public Optional<Long> getShardingItemExecuteLimit(Integer shardingItem) {
        return Optional.ofNullable(endIdContext.get(shardingItem));

    }
    public void setShardingItemExecuteLimit(Integer sharingItem,Long limit) {
        endIdContext.put(sharingItem, limit);
    }

    public Optional<Long> getShardingItemExecuteOffset(Integer shardingItem) {
        return Optional.ofNullable(endIdContext.get(shardingItem));

    }
    public void setShardingItemExecuteOffset(Integer sharingItem,Long offset) {
        endIdContext.put(sharingItem, offset);
    }
    public Optional<Long> getShardingItemExecuteEndId(Integer shardingItem) {
        return Optional.ofNullable(endIdContext.get(shardingItem));

    }
    public void setShardingItemExecuteEndId(Integer sharingItem,Long endId) {
        endIdContext.put(sharingItem, endId);
    }

    public Optional<Long> getShardingItemExecuteStartId(Integer shardingItem) {
        return Optional.ofNullable(startIdContext.get(shardingItem));

    }

    public void setShardingItemExecuteStartId(Integer sharingItem,Long startId) {
        startIdContext.put(sharingItem, startId);
    }

}
