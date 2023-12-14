package cn.tigger.boot.core.spring_batch.job;

import cn.tigger.boot.core.spring_batch.biz.order.Order;
import org.apache.shardingsphere.shardingjdbc.jdbc.core.datasource.ShardingDataSource;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.batch.BasicBatchConfigurer;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.boot.autoconfigure.transaction.TransactionManagerCustomizers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.Map;

@Configuration
public class OrderJobConfig {


    @Bean
    BasicBatchConfigurer batchConfigurer(BatchProperties properties, DataSource dataSource,
                                         ObjectProvider<TransactionManagerCustomizers> transactionManagerCustomizers) {
        DataSource target;
        if (dataSource instanceof ShardingDataSource) {
            Map<String, DataSource> dataSourceMap = ((ShardingDataSource) dataSource).getDataSourceMap();
            target = dataSourceMap.get("master");
        } else {
            throw new RuntimeException("找不到order-dev");
        }
        return new MyBatchConfigurer(properties, target,
                transactionManagerCustomizers.getIfAvailable());
    }

//    /**
//     * 默认库的job
//     */
//    @Bean
//    public Job orderJob(
//            final JobBuilderFactory jbf,
//            final StepBuilderFactory sbf,
//            @Qualifier("orderReader") ItemReader<Order> reader,
//            @Qualifier("messageWriter") ItemWriter<Order> writer
//    ) {
//
//
//        TaskletStep step = sbf.get("order-db")
//                .<Order, Order>chunk(1000)
//                .reader(reader)
//                .writer(writer)
//                .build();
//        return jbf
//                .get("order-job")
//                .incrementer(new RunIdIncrementer())
//                .start(step).build();
//
//    }
//
//
//    /**
//     * 默认库job的 reader
//     */
//    @Bean
//    public JdbcCursorItemReader<Order> orderReader(final DataSource ds
////            ,
////                                                   @Value("#{jobParameters[startId]}") String startId,
////                                                   @Value("#{jobParameters[endId]}") String endId
//    ) {
//        DataSource target;
//        if (ds instanceof ShardingDataSource) {
//            Map<String, DataSource> dataSourceMap = ((ShardingDataSource) ds).getDataSourceMap();
//            target = dataSourceMap.get("order-pressure");
//        } else {
//            throw new RuntimeException("找不到order-pressure");
//        }
//
//        return new JdbcCursorItemReaderBuilder<Order>()
//                .name("order-reader")
//                .dataSource(target)
////                .sql("SELECT * FROM `ts_order_2310_9` WHERE create_time BETWEEN '2023-10-18 00:00:00' AND '2023-10-18 23:59:59' AND network_id = 1001")
////                    .queryArguments(100)
//                .beanRowMapper(Order.class)
//                // 设置读取的最大实例条数
////                    .maxItemCount(10)
//                .build();
//    }
//
//    /**
//     * 默认库job的writer
//     */
//    @Bean
//    public JdbcBatchItemWriter<Order> orderWriter(final DataSource ds) {
//        DataSource target;
//        if (ds instanceof ShardingDataSource) {
//            Map<String, DataSource> dataSourceMap = ((ShardingDataSource) ds).getDataSourceMap();
//            target = dataSourceMap.get("order-dev");
//        } else {
//            throw new RuntimeException("找不到order-dev");
//        }
//        return new JdbcBatchItemWriterBuilder<Order>()
//                .dataSource(target)
//                .sql("INSERT INTO ts_order_2310_9 (`id`, `network_id`, `express_num`, `customer_id`, `customer_name`, `level`, `type`, `status`, `urgency`, `handle_type`, `handle_user_id`, `handle_user_name`, `create_time`, `finish_user_id`, `finish_user_name`,  `update_by`, `update_time`, `is_arbitration`, `arbitrate_type`, `feedback_type`, `version`, `feedback_cnt`, `hit_msg`, `order_source`) VALUES " +
//                        "(:id, :networkId, :expressNum, :customerId, :customerName, :level, :type, :status, :urgency,:handleType,:handleUserId, :handleUserName, :createTime,:finishUserId,:finishUserName,  :updateBy, :updateTime, :isArbitration, :arbitrateType, :feedbackType , :version, :feedbackCnt, :hitMsg,:orderSource)")
//                .beanMapped()
//                .build();
//    }

}