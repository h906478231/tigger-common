package cn.tigger.boot.core.spring_batch.job;

import cn.tigger.boot.core.spring_batch.listener.DataMigrationJobListener;
import cn.tigger.boot.domin.entity.OrderCreateRecord;
import org.apache.shardingsphere.shardingjdbc.jdbc.core.datasource.ShardingDataSource;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * 分库分表数据迁移配置
 * @author tigger
 * 2024/2/4 11:10
 **/
@Configuration
public class OrderRecordJobConfig {

    /**
     * 默认库的job
     */
    @Bean
    public Job shardingDataMigrationBatchJob(final DataSource ds,
                                             final JobBuilderFactory jbf,
                                             final StepBuilderFactory sbf, final DataMigrationJobListener listener,
                                             @Qualifier("orderRecordOriginReader") ItemReader<OrderCreateRecord> reader,
                                             @Qualifier("orderRecordOriginWriter") ItemWriter<OrderCreateRecord> writer
    ) {
        TaskletStep step = sbf.get("shardingDataMigrationBatchJob-step")
                // 指定一个循环处理的最大数量
                .<OrderCreateRecord, OrderCreateRecord>chunk(500)
                .reader(reader)
                .writer(writer)
                .build();
        return jbf
                .get("shardingDataMigrationBatchJob")
                .incrementer(new RunIdIncrementer())
                .listener(listener)
                .start(step).build();

    }


    /**
     * 该注解标识该bean的作用域为prototype,每次都重新生成,可以注入步骤的上下文用于@value获取参数,每次都是创建新的,因为要拿去上下文最新的start和end参数
     *
     * @param ds
     * @param start
     * @param end
     * @return
     */
    @StepScope
    @Bean
    public JdbcCursorItemReader<OrderCreateRecord> orderRecordOriginReader(final DataSource ds,
                                                                           @Value("#{jobParameters[startId]}") String start,
                                                                           @Value("#{jobParameters[endId]}") String end) {

        DataSource target = ds;
        // 创建一个拿取数据的数据源,不被spring管理,因为接入的sharding 所以不能直接用sharding的数据源,不然都会分片处理
        if (ds instanceof ShardingDataSource) {
            target = ((ShardingDataSource) ds).getDataSourceMap().get("master");
            if (target == null) {
                target = ds;
            }
        }
        return new JdbcCursorItemReaderBuilder<OrderCreateRecord>()
                .name("shardingDataMigrationBatchJob-reader")
                .dataSource(target)
                .sql("SELECT * from order_create_record where create_time > '" + start + "' and create_time < '" + end + "'")
//                    .queryArguments(100)
                .beanRowMapper(OrderCreateRecord.class)
                // 指定从当前位置开始读取
//                    .currentItemCount(10)
                // 设置读取的最大实例条数
//                    .maxItemCount(10)
                .build();
    }


    /**
     * 默认库job的writer
     */
    @Bean
    public JdbcBatchItemWriter<OrderCreateRecord> orderRecordOriginWriter(final DataSource ds) {

        return new JdbcBatchItemWriterBuilder<OrderCreateRecord>()
                .dataSource(ds)
                .sql("INSERT  INTO order_create_record(order_id,network_id,customer_id,order_num,message_id,order_status,type,chat_id,user_id,robot_user_id) " +
                        "VALUES (:orderId, :networkId, :customerId, :orderNum, :messageId, :orderStatus, :type, :chatId, :userId, :robotUserId)")
                .beanMapped()
                .build();
    }
}
