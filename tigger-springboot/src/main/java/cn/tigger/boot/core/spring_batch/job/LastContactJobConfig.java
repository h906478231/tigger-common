package cn.tigger.boot.core.spring_batch.job;

import cn.tigger.boot.core.spring_batch.biz.lastcontact.LastContactJobExecutionListener;
import cn.tigger.boot.core.spring_batch.biz.lastcontact.LastContactModel;
import cn.tigger.boot.core.spring_batch.biz.lastcontact.LastContactRedisBatchWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

import javax.sql.DataSource;
import java.util.function.Function;

/**
 *
 * @author tigger
 * 2024/2/4 11:09
 **/
@Configuration
public class LastContactJobConfig {
    /**
     * 群发任务uin迁移job
     */
    @Bean
    public Job lastContactJob(final JobBuilderFactory jbf,
                              final StepBuilderFactory sbf,
                              final LastContactJobExecutionListener listener,
                              @Qualifier("lastContactReader") ItemReader<LastContactModel> reader,
                              @Qualifier("lastContactWriter") ItemWriter<LastContactModel> writer
    ) {

        TaskletStep step = sbf.get("lastContact-step")
                .<LastContactModel, LastContactModel>chunk(1000)
                .reader(reader)
                .processor((Function<? super LastContactModel, ? extends LastContactModel>) t -> t)
                .writer(writer)
                .build();
        return jbf
                .get("lastContactJob")
                .incrementer(new RunIdIncrementer())
                .listener(listener)
                .start(step)
                .build();

    }

    /**
     * 热库job的reader
     */
    @StepScope
    @Bean
    public JdbcCursorItemReader<LastContactModel> lastContactReader(final DataSource ds,
                                                                    @Value("#{jobParameters[startId]}") String startId,
                                                                    @Value("#{jobParameters[endId]}") String endId
    ) {
        return new JdbcCursorItemReaderBuilder<LastContactModel>()
                .name("lastContact-reader")
                .dataSource(ds)
//                    .sql("SELECT wechat_user_uin, wechat_user_name, user_name from wechat_contact WHERE Wechat_Contact_Id > " + Integer.valueOf(startId) + " AND Wechat_Contact_Id <= " + Integer.valueOf(endId) + " and (user_name like '%@chatroom' or user_name like '%@im.chatroom')")
                .sql("SELECT wechat_user_uin, wechat_user_name, user_name from wechat_contact WHERE Wechat_Contact_Id > " + Integer.valueOf(startId) + " AND Wechat_Contact_Id <= " + Integer.valueOf(endId))
//                    .queryArguments(100)
                .beanRowMapper(LastContactModel.class)
                // 设置读取的最大实例条数
//                    .maxItemCount(10)
                .build();

    }

    /**
     * 热库job的writer
     */
    @Bean
    public LastContactRedisBatchWriter lastContactWriter(final RedisTemplate<String, String> redisTemplate) {
        return new LastContactRedisBatchWriter(redisTemplate);
    }
}
