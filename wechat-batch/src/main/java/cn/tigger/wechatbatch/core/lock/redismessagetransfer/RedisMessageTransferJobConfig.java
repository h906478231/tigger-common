package cn.tigger.wechatbatch.core.lock.redismessagetransfer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.List;

/**
 *
 * @author tigger
 * 2024/9/19 15:46
 **/
@Slf4j
@Configuration
public class RedisMessageTransferJobConfig {

    @Bean
    public Job redisMessageTransferJob(
            final JobBuilderFactory jbf,
            final StepBuilderFactory sbf,
            @Qualifier("redisMessageTransferReader") ItemReader<List<RedisMessageModel>> orderReader,
            @Qualifier("redisMessageTransferProcessor") ItemProcessor<List<RedisMessageModel>, List<String>> processor,
            @Qualifier("redisMessageTransferWriter") ItemWriter<List<String>> orderWriter


    ) {

        TaskletStep createOrderStep = sbf.get("redisMessageTransferStep")
                .<List<RedisMessageModel>, List<String>>chunk(500)
                .reader(orderReader)
                .processor(processor)
                .writer(orderWriter)
                .build();

        return jbf
                .get("redisMessageTransferJob")
                .incrementer(new RunIdIncrementer())
                .listener(new ContactRedisMessageTransferJobExecutionListener())
                .start(createOrderStep)
                .build();

    }

//    @StepScope
//    @Bean
//    public RedisZsetReader redisMessageTransferReader(RedisTemplate<String, String> redisTemplate
//    ) {
//        return new RedisZsetReader(redisTemplate);
//    }

    @Bean
    public MessageProcessor redisMessageTransferProcessor(LockMapper lockMapper
    ) {
        return new MessageProcessor(lockMapper);
    }
    /**
     */
    @Bean
    public RedisMessageWriter redisMessageTransferWriter(@Qualifier("writeRedisTemplate") RedisTemplate<String, String> redisTemplate) {
        String targetKey = "messageRecordNew";
        return new RedisMessageWriter(redisTemplate, targetKey);
    }



    @Bean
    public Job chatRoomRedisMessageTransferJob(
            final JobBuilderFactory jbf,
            final StepBuilderFactory sbf,
            @Qualifier("redisMessageTransferReader") ItemReader<List<RedisMessageModel>> orderReader,
            @Qualifier("chatRoomRedisMessageTransferProcessor") ItemProcessor<List<RedisMessageModel>, List<String>> processor,
            @Qualifier("redisMessageTransferWriter") ItemWriter<List<String>> orderWriter


    ) {

        TaskletStep createOrderStep = sbf.get("chatRoomRedisMessageTransferStep")
                .<List<RedisMessageModel>, List<String>>chunk(500)
                .reader(orderReader)
                .processor(processor)
                .writer(orderWriter)
                .build();

        return jbf
                .get("chatRoomRedisMessageTransferJob")
                .incrementer(new RunIdIncrementer())
                .listener(new ChatRoomRedisMessageTransferJobExecutionListener())
                .start(createOrderStep)
                .build();

    }

    @Bean
    public ChatRoomMessageProcessor chatRoomRedisMessageTransferProcessor(LockMapper lockMapper
    ) {
        return new ChatRoomMessageProcessor(lockMapper);
    }



}
