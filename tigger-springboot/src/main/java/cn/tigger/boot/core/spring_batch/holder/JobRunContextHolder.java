package cn.tigger.boot.core.spring_batch.holder;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author gim
 */
public class JobRunContextHolder {

  public static JobRunContextHolder INSTANCE = new JobRunContextHolder();

  /**
   * 存放当前分片结束的Id
   */
  public static final Map<Integer, String> endIdContext = new ConcurrentHashMap<>();

  /**
   * 存放当前分片开始的Id
   */
  public static final Map<Integer, String> startIdContext = new ConcurrentHashMap<>();


  public Optional<String> getShardingItemExecuteEndId(Integer shardingItem) {
    return Optional.ofNullable(endIdContext.get(shardingItem));

  }
  public void setShardingItemExecuteEndId(Integer sharingItem,String endId) {
    endIdContext.put(sharingItem, endId);
  }

  public Optional<String> getShardingItemExecuteStartId(Integer shardingItem) {
    return Optional.ofNullable(startIdContext.get(shardingItem));

  }

  public void setShardingItemExecuteStartId(Integer sharingItem,String startId) {
    startIdContext.put(sharingItem, startId);
  }


}
