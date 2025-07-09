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
import org.springframework.web.bind.annotation.RequestMapping;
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
@RequestMapping("/utils")
public class UtilsJobController {


    @GetMapping("/countSqlCnt")
    public String contactRedisMessageTransferJob() throws Exception {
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

}
