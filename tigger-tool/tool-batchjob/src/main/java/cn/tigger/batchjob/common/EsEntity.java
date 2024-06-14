package cn.tigger.batchjob.common;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * es实体接口
 * @author tigger
 * 2024/6/14 9:39
 **/
public interface EsEntity {


    /**
     * 获取es: _id
     * @return
     */
    @JsonIgnore
    String getEsId();
}
