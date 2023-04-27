package cn.tigger.redis.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * @author tigger
 * 2023/4/27 21:50
 **/
public class Jsons {

    private static final ObjectMapper JACKSON = new ObjectMapper();

    public static ObjectMapper getInstance() {
        return JACKSON;
    }


    static {
        // 反序列化
        JACKSON.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
        JACKSON.configure(DeserializationFeature.READ_ENUMS_USING_TO_STRING, true);
        JACKSON.configure(DeserializationFeature.USE_JAVA_ARRAY_FOR_JSON_ARRAY, true);
        // 支持反序列化存在未知的属性的bean
        JACKSON.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);
        // 序列化
        JACKSON.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }


    public static <T> T parse(String value, Class<T> clazz) {
        T t = null;
        try {
            t = JACKSON.readValue(value, clazz);
        } catch (JsonProcessingException e) {
            return null;
        }
        return t;
    }

    public static <T> T convertObj(Object value, Class<T> clazz) {
        T t = null;
        try {
            t = JACKSON.readValue(toJson(value), clazz);
        } catch (JsonProcessingException e) {
            return null;
        }
        return t;
    }

    public static String toJson(Object value) {
        String result = null;
        try {
            result = JACKSON.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return null;
        }
        return result;
    }


}
