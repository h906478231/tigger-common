package cn.tigger.redis.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * jackson config
 *
 * @author tigger
 * 2022/8/30 21:49
 **/
@Configuration
public class JacksonConfig {

    /**
     * jackson 解析器的配置
     *
     * @return
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper json = new ObjectMapper();
        // 反序列化
        json.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
        json.configure(DeserializationFeature.READ_ENUMS_USING_TO_STRING, true);
        json.configure(DeserializationFeature.USE_JAVA_ARRAY_FOR_JSON_ARRAY, true);
        // 支持反序列化存在未知的属性的bean
        json.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // 序列化
        json.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        return json;
    }

}
