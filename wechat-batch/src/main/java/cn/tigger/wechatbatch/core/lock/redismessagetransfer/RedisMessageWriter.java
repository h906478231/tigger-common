package cn.tigger.wechatbatch.core.lock.redismessagetransfer;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.batch.item.ItemWriter;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SessionCallback;

import java.util.List;

/**
 *
 * @author tigger
 * 2024/9/19 16:57
 **/
@Slf4j
public class RedisMessageWriter implements ItemWriter<List<String>> {
    private final RedisTemplate<String, String> template;

    private final String targetKey;

    public RedisMessageWriter(RedisTemplate<String, String> template, String targetKey) {
        this.template = template;
        this.targetKey = targetKey;
    }


    @Override
    public void write(List<? extends List<String>> items) throws Exception {
        if(CollectionUtils.isEmpty(items)){
            return;
        }
        template.executePipelined(new SessionCallback<Object>() {
            @Override
            public <K, V> Object execute(RedisOperations<K, V> operations) throws DataAccessException {
                for (List<String> item : items) {
                    log.info("write: {}", item.size());
                    for (String i : item) {
                        log.info("writeContent: {}", i);
                        operations.opsForList().rightPush((K) targetKey, (V) i);
                    }
                }
                return null;
            }
        });
    }
}
