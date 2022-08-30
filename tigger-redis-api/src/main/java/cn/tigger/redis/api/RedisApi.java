package cn.tigger.redis.api;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.beans.BeansException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * redis api
 *
 * String 序列化 -》
 *
 * 对象序列化   -》
 *      1）注意事项：
 *          1.对对象序列化会在redis中额外保存一个class类型的字段
 *          2.每个对象都是一个json字符串的数组形式
 *      example:
 *      [
 *          "cn.tigger.redis.domain.UserInfo",
 *          {
 *              "name": "userInfo",
 *              "age": 3,
 *              "outUser": [
 *                  "cn.tigger.redis.domain.OutUser",
 *                  {
 *                 "outAge": 1
 *                  }
 *              ],
 *              "innerUser": [
 *                  "cn.tigger.redis.domain.UserInfo$InnerUser",
 *                  {
 *                      "innerAge": 2,
 *                      "innerName": "innerName"
 *                  }
 *              ]
 *          }
 *      ]
 *   [使用手册]
 *      1.忽略序列化字段 ->
 *                      使用 {@link JsonIgnore} 注解
 *                      example:
 *                          {@code example @JsonIgnore}
 *      2.data格式日期格式化为String存储,同时需要指定时区, 否则存储的时间会相差8小时  ->
 *                      使用 {@link JsonFormat} 注解, 如果不指定格式化 pattern, 则以long型数字存储, 但是clazz还是"java.util.Date"
 *                      example:
 *                          {@code example @JsonFormat(pattern = "yyyy-MM-dd",timezone = "GMT+8")}
 *      3.
 *
 *
 * @author tigger
 * 2022/8/30 20:33
 **/
@ConditionalOnClass({RedisTemplate.class})
@Component
public class RedisApi implements ApplicationContextAware {

    private RedisTemplate redisTemplate;
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        if (redisTemplate == null) {
            this.redisTemplate = applicationContext.getBean("redisTemplate", RedisTemplate.class);
        }
        if (this.stringRedisTemplate == null) {
            this.stringRedisTemplate = applicationContext.getBean("stringRedisTemplate", StringRedisTemplate.class);
        }
    }


    /**
     * 删除 key
     *
     * @param key
     * @return
     */
    public boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    /**
     * 设置k - v
     *
     * @param key
     * @param value
     */
    public void set(String key, String value) {
        stringRedisTemplate.opsForValue().set(key, value);
    }

    public void setObj(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }


    public <T> T get(String key) {
        return (T) redisTemplate.opsForValue().get(key);
    }

    public <T> T getObj(String key, Class<T> clazz) {
        Object o = redisTemplate.opsForValue().get(key);
        return clazz.cast(o);
    }


}
