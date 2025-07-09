package cn.tigger.redis.api;

import cn.tigger.redis.utils.Jsons;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * redis api
 * <p>
 * String 序列化 -》
 * <p>
 * 对象序列化   -》
 * 1）注意事项：
 * 1.对对象序列化会在redis中额外保存一个class类型的字段
 * 2.每个对象都是一个json字符串的数组形式
 * example:
 * [
 * "cn.tigger.redis.domain.UserInfo",
 * {
 * "name": "userInfo",
 * "age": 3,
 * "outUser": [
 * "cn.tigger.redis.domain.OutUser",
 * {
 * "outAge": 1
 * }
 * ],
 * "innerUser": [
 * "cn.tigger.redis.domain.UserInfo$InnerUser",
 * {
 * "innerAge": 2,
 * "innerName": "innerName"
 * }
 * ]
 * }
 * ]
 * [使用手册]
 * 1.忽略序列化字段 ->
 * 使用 {@link JsonIgnore} 注解
 * example:
 * {@code example @JsonIgnore}
 * 2.data格式日期格式化为String存储,同时需要指定时区, 否则存储的时间会相差8小时  ->
 * 使用 {@link JsonFormat} 注解, 如果不指定格式化 pattern, 则以long型数字存储, 但是clazz还是"java.util.Date"
 * example:
 * {@code example @JsonFormat(pattern = "yyyy-MM-dd",timezone = "GMT+8")}
 * 3.
 *
 * @author tigger
 * 2022/8/30 20:33
 **/
@Slf4j
@ConditionalOnClass({RedisTemplate.class})
@Component
public class RedisApi implements ApplicationContextAware, InitializingBean {

    private RedisTemplate redisTemplate;
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.redisTemplate = applicationContext.getBean("redisTemplate", RedisTemplate.class);
        this.stringRedisTemplate = applicationContext.getBean("stringRedisTemplate", StringRedisTemplate.class);
    }

    @Override
    public void afterPropertiesSet() {
        if (null == redisTemplate) {
            throw new RuntimeException("redisTemplate not exist, please check AutoConfiguration class Or use @Bean to inject it");
        }
        if (null == stringRedisTemplate) {
            throw new RuntimeException("stringRedisTemplate not exist, please check AutoConfiguration class Or use @Bean to inject it");
        }
    }


    /**
     * 删除 key
     *
     * @param key key
     * @return Boolean
     */
    public boolean delete(String key) {
        if (null == key) {
            return false;
        }
        Boolean deleteFlag = redisTemplate.delete(key);
        return deleteFlag != null && deleteFlag;
    }

    /**
     * 设置k - v
     *
     * @param key   key
     * @param value value
     */
    public void set(String key, String value) {
        stringRedisTemplate.opsForValue().set(key, value);
    }

    /**
     * 设置对象
     *
     * @param key
     * @param value
     */
    public void setObj(String key, Object value, Long expireTime, TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, expireTime, timeUnit);
    }

    /**
     * 设置对象
     *
     * @param key
     * @param value
     */
    public void setObj(String key, Object value) {
        if (value == null) {
            log.error("redis设置null值, key: {}", key);
            return;
        }
        redisTemplate.opsForValue().set(key, value);
    }


    public String get(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    public <T> T getObj(String key, Class<T> clazz) {
        if (key == null) {
            return null;
        }
        Object result = redisTemplate.opsForValue().get(key);
        if (null == result) {
            return null;
        }
        return Jsons.convertObj(result, clazz);
    }


    public Boolean hasKey(String key) {
        return stringRedisTemplate.hasKey(key);
    }

    public Boolean expire(String key, Long timeout, TimeUnit unit) {
        return stringRedisTemplate.expire(key, timeout, unit);
    }

    public Long getExpire(String key) {
        return stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    }


    // hash increase
    public Long hIncr(String key, String hashKey, Long delta) {
        return redisTemplate.opsForHash().increment(key, hashKey, delta);
    }

    public Long hIncr(String key, String hashKey) {
        return redisTemplate.opsForHash().increment(key, hashKey, 1L);
    }



    // hash get
    public Object hGet(String key, String hashKey) {
        return redisTemplate.opsForHash().get(key, hashKey);
    }

    // hash set
    public void hSet(String key, String hashKey, Object value) {
        redisTemplate.opsForHash().put(key, hashKey, value);
    }

    // hash delete
    public void hDel(String key, String hashKey) {
        redisTemplate.opsForHash().delete(key, hashKey);
    }
    /**
     * -- 定义Lua脚本
     * local value = redis.call('GET', 'key1')
     * redis.call('SET', 'key2', value)
     * <p>
     * -- 调用Lua脚本
     * redis-cli --eval script.lua
     *
     * @param script
     * @param keys
     * @param args
     * @return
     */
    public <T> T executeScript(RedisScript<T> script, List<String> keys, Object... args) {
        return (T) redisTemplate.execute(script, keys, args);
    }


    /**
     * scan 扫描,默认单词扫描1000条数据
     *
     * @param pattern 匹配key
     * @return
     */
    public Set<String> scan(String pattern) {
        int perScanCount = 1000;
        return (Set<String>) redisTemplate.executePipelined((RedisCallback<Set<String>>) connection -> {
            Set<String> keys = new HashSet<>();
            Cursor<byte[]> cursor = connection.scan(ScanOptions.scanOptions().count(perScanCount).match(pattern).build());
            while (cursor.hasNext()) {
                keys.add(new String(cursor.next()));
            }
            log.debug("scan key size: {}", keys.size());
            return keys;
        });
    }

    public void zset(String key, String value, long score){
        redisTemplate.opsForZSet().add(key, value, score);
    }
}
