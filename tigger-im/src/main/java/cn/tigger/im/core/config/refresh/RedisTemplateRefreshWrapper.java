package cn.tigger.im.core.config.refresh;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * redis刷新包装类
 *
 * @author tigger
 * 2023/8/15 17:10
 **/
@Component
public class RedisTemplateRefreshWrapper {

    private RedisTemplate<String, String> redisTemplate;


    @Autowired
    public RedisTemplateRefreshWrapper(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Method to update the RedisTemplate instance
    public void updateRedisTemplate(RedisTemplate<String, String> newRedisTemplate) {
        // Assign the new RedisTemplate instance
        this.redisTemplate = newRedisTemplate;
    }


}
