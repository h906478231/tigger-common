package cn.tigger.boot.core.spring_batch.job;

import cn.tigger.boot.core.spring_batch.biz.grouptask.GroupMessageTask;
import cn.tigger.boot.core.spring_batch.biz.grouptask.UinRefModel;
import cn.tigger.boot.core.spring_batch.biz.message.EsHistoryMessage;
import cn.tigger.boot.core.spring_batch.biz.message.Message;
import cn.tigger.boot.core.spring_batch.biz.message.MessageJobExecutionListener;
import cn.tigger.boot.core.spring_batch.biz.order.Order;
import cn.tigger.boot.core.spring_batch.support.es.ElasticSearchBatchWriter;
import cn.tigger.boot.core.spring_batch.support.es.ElasticSearchBatchWriterBuilder;
import org.apache.shardingsphere.shardingjdbc.jdbc.core.datasource.ShardingDataSource;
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
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Configuration
public class MessageJobConfig {



    /**
     * 默认库的job
     */
    @Bean
    public Job messageJob(
            final JobBuilderFactory jbf,
            final StepBuilderFactory sbf,
            final MessageJobExecutionListener listener,
            @Qualifier("messageReader") ItemReader<Message> reader,
            @Qualifier("messageWriter") ItemWriter<EsHistoryMessage> writer
    ) {


        TaskletStep step = sbf.get("message-db")
                .<Message, EsHistoryMessage>chunk(2000)
                .reader(reader)
                .processor((Function<? super Message, ? extends EsHistoryMessage>) EsHistoryMessage::new)
                .writer(writer)
                .build();
        return jbf
                .get("messageJob")
                .incrementer(new RunIdIncrementer())
                .listener(listener)
                .start(step).build();

    }


    /**
     * 默认库job的 reader
     */
    @Bean
    @StepScope
    public JdbcCursorItemReader<Message> messageReader(final DataSource ds
            ,
                                                   @Value("#{jobParameters[startId]}") String startId,
                                                   @Value("#{jobParameters[endId]}") String endId
    ) {
        DataSource target;
        if (ds instanceof ShardingDataSource) {
            Map<String, DataSource> dataSourceMap = ((ShardingDataSource) ds).getDataSourceMap();
            target = dataSourceMap.get("message-test");
        } else {
            throw new RuntimeException("找不到message-test");
        }

        return new JdbcCursorItemReaderBuilder<Message>()
                .name("message-reader")
                .dataSource(target)
                .sql("SELECT * FROM `message_7d`  WHERE Msg_Type IN ('1','3','43', '49')")
//                    .queryArguments(100)
                .beanRowMapper(Message.class)
                // 设置读取的最大实例条数
//                    .maxItemCount(10)
                .build();
    }

    /**
     * 默认库job的writer
     */
    @Bean
    public ElasticSearchBatchWriter<EsHistoryMessage> messageWriter(final ElasticsearchOperations operations) {
        // es
        return new ElasticSearchBatchWriterBuilder<EsHistoryMessage>()
                .template(operations)
                .indexName("message_2023_1")
                .targetClazz(EsHistoryMessage.class)
                .build();
    }

}