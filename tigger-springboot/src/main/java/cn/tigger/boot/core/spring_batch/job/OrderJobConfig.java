package cn.tigger.boot.core.spring_batch.job;

import cn.tigger.boot.core.spring_batch.biz.order.Order;
import cn.tigger.boot.core.spring_batch.support.es.ElasticSearchBatchWriter;
import cn.tigger.boot.core.spring_batch.support.es.ElasticSearchBatchWriterBuilder;
import lombok.extern.slf4j.Slf4j;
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
import java.util.Map;

@Slf4j
@Configuration
public class OrderJobConfig {




    /**
     * 默认库的job
     */
    @Bean
    public Job orderJob(
            final JobBuilderFactory jbf,
            final StepBuilderFactory sbf,
            @Qualifier("orderToEsReader") ItemReader<Order> reader,
            @Qualifier("orderToEsWriter") ItemWriter<Order> writer
    ) {


        TaskletStep step = sbf.get("order-db")
                .<Order, Order>chunk(2000)
                .reader(reader)
                .writer(writer)
                .build();
        return jbf
                .get("orderJob")
                .incrementer(new RunIdIncrementer())
                .start(step).build();

    }


    /**
     * 默认库job的 reader
     */
    @Bean
    @StepScope
    public JdbcCursorItemReader<Order> orderToEsReader(final DataSource ds
            ,
                                                       @Value("#{jobParameters[startId]}") String startId,
                                                       @Value("#{jobParameters[endId]}") String endId
    ) {
        DataSource target;
        if (ds instanceof ShardingDataSource) {
            Map<String, DataSource> dataSourceMap = ((ShardingDataSource) ds).getDataSourceMap();
            target = dataSourceMap.get("order-dev");
        } else {
            throw new RuntimeException("找不到message-test");
        }

        return new JdbcCursorItemReaderBuilder<Order>()
                .name("order-reader")
                .dataSource(target)
                .sql("SELECT * FROM `ts_order_2310_12`")
//                    .queryArguments(100)
                .beanRowMapper(Order.class)
                // 设置读取的最大实例条数
//                    .maxItemCount(10)
                .build();
    }

    /**
     * 默认库job的writer
     */
    @Bean
    public ElasticSearchBatchWriter<Order> orderToEsWriter(final ElasticsearchOperations operations) {
        // es
        return new ElasticSearchBatchWriterBuilder<Order>()
                .template(operations)
                .indexName("order_202401_0")
                .targetClazz(Order.class)
                .build();
    }
}