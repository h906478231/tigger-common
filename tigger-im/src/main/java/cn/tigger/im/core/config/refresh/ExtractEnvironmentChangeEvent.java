package cn.tigger.im.core.config.refresh;

import cn.hutool.extra.spring.SpringUtil;
import cn.tigger.redis.config.RedisConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author tigger
 * 2023/8/15 18:47
 **/
@ConditionalOnClass(EnvironmentChangeEvent.class)
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ExtractEnvironmentChangeEvent implements ApplicationListener<EnvironmentChangeEvent> {


    @Override
    public void onApplicationEvent(EnvironmentChangeEvent event) {
        log.info("收到自定义的 EnvironmentChangeEvent 事件");
        System.out.println("event = " + event);

        RedisTemplateRefreshWrapper redisTemplateRefreshWrapper = SpringUtil.getBean("redisTemplateRefreshWrapper", RedisTemplateRefreshWrapper.class);
        RedisConfig redisConfig = SpringUtil.getBean("redisConfig", RedisConfig.class);
        // 创建工厂
        RedisProperties properties = SpringUtil.getBean(RedisProperties.class);
        RedisStandaloneConfiguration standaloneConfiguration = new RedisStandaloneConfiguration(properties.getHost(), properties.getPort());
        standaloneConfiguration.setDatabase(properties.getDatabase());
        standaloneConfiguration.setPassword(properties.getPassword());
        RedisConnectionFactory factory = new LettuceConnectionFactory(standaloneConfiguration);
        StringRedisTemplate redisTemplate = new StringRedisTemplate();
        redisTemplate.setConnectionFactory(factory);
        redisTemplateRefreshWrapper.updateRedisTemplate(redisTemplate);
    }


    public static void main(String[] args) {
        List<SortModel> list = new ArrayList<>();
        list.add(new SortModel("小三", 3L));
        list.add(new SortModel("小白", 6L));
        list.add(new SortModel("小刘子", 6L));
        list.add(new SortModel("小黑", 6L));
        list.add(new SortModel("小明", 1L));
        List<SortModel> collect = list.stream().sorted().collect(Collectors.toList());

        System.out.println("collect = " + collect);


    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SortModel implements Comparable<SortModel> {
        private String name;
        private Long time;

        @Override
        public int compareTo(SortModel o) {
            if (o.getTime() == this.getTime()) {
                return 0;
            }
            return o.getTime() - this.getTime() > 1 ? 1 : -1;
        }
    }
}
