package cn.tigger.wechatbatch.controller;

import cn.hutool.extra.spring.SpringUtil;
import cn.tigger.wechatbatch.core.lock.redismessagetransfer.ChatRoomRedisKeyContextHolder;
import cn.tigger.wechatbatch.core.lock.redismessagetransfer.ContactRedisKeyContextHolder;
import cn.tigger.wechatbatch.core.lock.redismessagetransfer.LockJobConstant;
import cn.tigger.wechatbatch.core.lock.redismessagetransfer.MsgCreateTimeFilterContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

/**
 *
 * @author tigger
 * 2024/9/19 17:44
 **/
@Slf4j
@RestController
@Validated
//@RequestMapping("${application.prefix}/lock")
public class LockJobController {


    @GetMapping("/redisMessageTransferJob")
    public String contactRedisMessageTransferJob() throws Exception {
        initDataKeys();
        JobParameters contactJobParameters = new JobParametersBuilder()
                .addString(LockJobConstant.MESSAGE_KEY, ContactRedisKeyContextHolder.getAndRemove())
                .toJobParameters();
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                SpringUtil.getBean("jobLauncher", JobLauncher.class).run(SpringUtil.getBean("redisMessageTransferJob", Job.class), contactJobParameters);
            } catch (Exception e) {
                log.error("任务执行失败, e: {}", ExceptionUtils.getStackTrace(e));
            }
        });
        return "ok";
    }

    @GetMapping("/chatRoomRedisMessageTransferJob")
    public String chatRoomRedisMessageTransferJob() throws Exception {

        initChatRoomDataKeys();
        JobParameters chatRoomJobParameters = new JobParametersBuilder()
                .addString(LockJobConstant.MESSAGE_KEY, ChatRoomRedisKeyContextHolder.getAndRemove())
                .toJobParameters();
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                SpringUtil.getBean("jobLauncher", JobLauncher.class).run(SpringUtil.getBean("chatRoomRedisMessageTransferJob", Job.class), chatRoomJobParameters);
            } catch (Exception e) {
                log.error("任务执行失败, e: {}", ExceptionUtils.getStackTrace(e));
            }
        });
        return "ok";
    }


    private void initDataKeys() {
        RedisTemplate<String, String> redisTemplate = SpringUtil.getBean("readRedisTemplate", RedisTemplate.class);
        Set<String> keys = redisTemplate.keys(LockJobConstant.REDIS_MESSAGE_RECORD_KEY);
        if (CollectionUtils.isEmpty(keys)) {
            throw new RuntimeException("没有可处理的数据");
        }
        ContactRedisKeyContextHolder.clearAll();
        for (String key : keys) {
            if (Pattern.matches(LockJobConstant.EXCLUDE_IPAD_CHAT_ROOM_REGULAR, key)
                    || Pattern.matches(LockJobConstant.EXCLUDE_WEB_CHAT_ROOM_REGULAR, key)) {
                continue;
            }
            ContactRedisKeyContextHolder.put(key);
        }
        log.info("执行数据大小, 好友: {}", ContactRedisKeyContextHolder.size());
        MsgCreateTimeFilterContextHolder.setTime(new Date());

        // 打印所有key 的消息数量
        //        Map<String,Integer> countMap = new HashMap<>();
        //        for (String key : keys) {
        //            Set<String> messages = SpringUtil.getBean("redisTemplate", RedisTemplate.class).opsForZSet().reverseRange(key, 0L, -1L);
        //            countMap.put(key, messages.size());
        //        }
        //        countMap.entrySet().stream().max(Map.Entry.comparingByValue()).ifPresent(entry -> {
        //            log.info("最大的key: {}, 消息数量: {}", entry.getKey(), entry.getValue());
        //        });

    }

    private void initChatRoomDataKeys() {
        RedisTemplate<String, String> redisTemplate = SpringUtil.getBean("readRedisTemplate", RedisTemplate.class);
        Set<String> keys = redisTemplate.keys(LockJobConstant.REDIS_MESSAGE_RECORD_KEY);
        if (CollectionUtils.isEmpty(keys)) {
            throw new RuntimeException("没有可处理的数据");
        }
        ChatRoomRedisKeyContextHolder.clearAll();
        for (String key : keys) {
            if (Pattern.matches(LockJobConstant.EXCLUDE_IPAD_CHAT_ROOM_REGULAR, key)
                    || Pattern.matches(LockJobConstant.EXCLUDE_WEB_CHAT_ROOM_REGULAR, key)) {
                ChatRoomRedisKeyContextHolder.put(key);
            }
        }
        log.info("执行数据大小, 群聊 : {}", ChatRoomRedisKeyContextHolder.size());

        MsgCreateTimeFilterContextHolder.setTime(new Date());

        // 打印所有key 的消息数量
        //        Map<String,Integer> countMap = new HashMap<>();
        //        for (String key : keys) {
        //            Set<String> messages = SpringUtil.getBean("redisTemplate", RedisTemplate.class).opsForZSet().reverseRange(key, 0L, -1L);
        //            countMap.put(key, messages.size());
        //        }
        //        countMap.entrySet().stream().max(Map.Entry.comparingByValue()).ifPresent(entry -> {
        //            log.info("最大的key: {}, 消息数量: {}", entry.getKey(), entry.getValue());
        //        });

    }
}
