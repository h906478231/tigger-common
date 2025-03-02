package cn.tigger.wechatbatch.core.lock.redismessagetransfer;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * @author tigger
 * 2024/9/19 16:20
 **/
@StepScope
@Component("redisMessageTransferReader")
@Slf4j
public class RedisZsetReader implements ItemReader<List<RedisMessageModel>> {

    @Value("#{jobParameters[messageKey]}")
    public String messageKey;
    private boolean readed = false;


    @Override
    public List<RedisMessageModel> read() {
        if (readed) {
            log.debug("已经处理过的key: {}", messageKey);
            return null;
        }
        readed = true;
        Set<String> messages = SpringUtil.getBean("readRedisTemplate", RedisTemplate.class).opsForZSet().reverseRange(messageKey, 0L, -1L);
        if(CollectionUtils.isEmpty(messages)){
            messages = new HashSet<>();
        }
        log.info("read: {}, messageKey: {}", messages.size(), messageKey);
        List<RedisMessageModel> results = new ArrayList<>();
        for (String message : messages) {
            JSONObject messageObj = JSON.parseObject(message);
            String uin = messageObj.getString("uin") == null? messageObj.getString("Uin"): messageObj.getString("uin");
            String msgId = messageObj.getString("msgId") == null? messageObj.getString("MsgId"): messageObj.getString("msgId");
            Long msgTime = messageObj.getLong("createTime") == null? messageObj.getLong("CreateTime"): messageObj.getLong("createTime");
            if(StringUtils.isAnyBlank(uin, msgId)|| msgTime == null){
                log.error("[迁移消息]: 迁移参数异常: {}", message);
                continue;
            }
            if(msgTime >= MsgCreateTimeFilterContextHolder.getTime()){
                log.info("[迁移消息] 消息大于当前时间: time: {}, message: {}", MsgCreateTimeFilterContextHolder.getTime(), message);
                continue;
            }
            RedisMessageModel model = new RedisMessageModel();
            model.setUin(uin);
            model.setMsgId(msgId);
            model.setContent(message);
            results.add(model);
        }
        return results;
//        return messages.stream().map(it -> {
//            JSONObject messageObj = JSON.parseObject(it);
//            String uin = messageObj.getString("uin") == null? messageObj.getString("Uin"): messageObj.getString("uin");
//            String msgId = messageObj.getString("msgId") == null? messageObj.getString("MsgId"): messageObj.getString("msgId");
//            if(StringUtils.isAnyBlank(uin, msgId)){
//                log.error("[迁移消息]: 迁移参数异常: {}", it);
//            }
//            RedisMessageModel model = new RedisMessageModel();
//            model.setUin(uin);
//            model.setMsgId(msgId);
//            model.setContent(it);
//            return model;
//        }).collect(Collectors.toList());
    }
}
