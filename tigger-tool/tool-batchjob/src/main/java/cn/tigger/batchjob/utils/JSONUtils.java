package cn.tigger.batchjob.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;

/**
 * @author hu
 * 2022/7/6 16:36
 **/
public class JSONUtils {
    /**
     * 参数异常范围null
     * 值不存在,则返回null
     *
     * @param jsonObject
     * @param fieldName
     * @return
     */
    public static String getString(JSONObject jsonObject, String fieldName) {
        return getString(jsonObject, fieldName, null);
    }

    /**
     * 参数异常范围null
     * 值不存在,则返回null
     *
     * @param jsonObject
     * @param fieldName
     * @return
     */
    public static Integer getInteger(JSONObject jsonObject, String fieldName) {
        return getInteger(jsonObject, fieldName, null);

    }

    /**
     * 参数异常范围null
     * 值不存在,则返回null
     *
     * @param jsonObject
     * @param fieldName
     * @return
     */
    public static Long getLong(JSONObject jsonObject, String fieldName) {
        return getLong(jsonObject, fieldName, null);
    }

    /**
     * 参数异常范围null
     * 值不存在,则返回默认值
     *
     * @param jsonObject
     * @param fieldName
     * @param defaultValue
     * @return
     */
    public static String getString(JSONObject jsonObject, String fieldName, String defaultValue) {
        if (jsonObject == null || StrUtil.isBlank(fieldName)) {
            return null;
        }
        String otherFieldName = getBigOrSmallFieldName(fieldName);
        return jsonObject.getString(fieldName) == null
                ? jsonObject.getString(otherFieldName) == null
                ? defaultValue
                : jsonObject.getString(otherFieldName)
                : jsonObject.getString(fieldName) == null ? defaultValue : jsonObject.getString(fieldName);
    }

    /**
     * 参数异常范围null
     * 值不存在,则返回默认值
     *
     * @param jsonObject
     * @param fieldName
     * @param defaultValue
     * @return
     */
    public static Integer getInteger(JSONObject jsonObject, String fieldName, Integer defaultValue) {
        if (jsonObject == null || StrUtil.isBlank(fieldName)) {
            return null;
        }
        String otherFieldName = getBigOrSmallFieldName(fieldName);
        return jsonObject.getInteger(fieldName) == null
                ? jsonObject.getInteger(otherFieldName) == null
                ? defaultValue
                : jsonObject.getInteger(otherFieldName)
                : jsonObject.getInteger(fieldName) == null ? defaultValue : jsonObject.getInteger(fieldName);
    }

    /**
     * 参数异常范围null
     * 值不存在,则返回默认值
     *
     * @param jsonObject
     * @param fieldName
     * @param defaultValue
     * @return
     */
    public static Long getLong(JSONObject jsonObject, String fieldName, Long defaultValue) {
        if (jsonObject == null || StrUtil.isBlank(fieldName)) {
            return null;
        }
        String otherFieldName = getBigOrSmallFieldName(fieldName);
        return jsonObject.getLong(fieldName) == null
                ? jsonObject.getLong(otherFieldName) == null
                    ? defaultValue
                    : jsonObject.getLong(otherFieldName)
                : jsonObject.getLong(fieldName) == null ? defaultValue : jsonObject.getLong(fieldName);
    }

    /**
     * 获取首字母大小或小写的字段名称,传入大写,返回小写,反之相反
     *
     * @param fieldName
     * @return
     */
    private static String getBigOrSmallFieldName(String fieldName) {
        String otherFieldName;
        char first = fieldName.charAt(0);
        if (((int) first) >= 97 && ((int) first) <= 122) {
            otherFieldName = ((char) (first - 32)) + fieldName.substring(1);
        } else {
            otherFieldName = ((char) (first + 32)) + fieldName.substring(1);
        }
        return otherFieldName;
    }
}
