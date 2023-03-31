package cn.tigger.boot.core.spring_batch;

import cn.tigger.boot.core.druid.dynamic_ds.DynamicDataSouceType;
import cn.tigger.boot.core.druid.dynamic_ds.DynamicDruidDataSource;
import cn.tigger.boot.core.spring_batch.es.ElasticSearchBatchWriter;
import cn.tigger.boot.core.spring_batch.es.ElasticSearchBatchWriterBuilder;
import cn.tigger.boot.core.spring_batch.listener.DataMigrationJobListener;
import cn.tigger.boot.domin.entity.Customer;
import cn.tigger.boot.domin.entity.OrderCreateRecord;
import org.apache.shardingsphere.shardingjdbc.jdbc.core.datasource.ShardingDataSource;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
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
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;

import javax.sql.DataSource;
import java.util.Map;

/**
 * @author tigger
 * 2023/3/2 20:00
 **/
@EnableBatchProcessing
@Configuration
public class BatchConfig {

    /**
     * mysql数据库batchjob配置
     */
    @Configuration
    public static class MysqlBatchJobConfig {

        /**
         * 默认库的job
         */
        @Bean
        public Job dfJob(final DataSource ds,
                         final JobBuilderFactory jbf,
                         final StepBuilderFactory sbf
        ) {

            TaskletStep step = sbf.get("dfFile-db")
                    .<Customer, Customer>chunk(500)
                    .reader(dfFileReader())
                    .writer(dfJdbcWriter(ds))
                    .build();
            return jbf
                    .get("df-job")
                    .incrementer(new RunIdIncrementer())
                    .start(step).build();

        }

        /**
         * 热库的job
         */
        @Bean
        public Job hotJob(final DataSource ds,
                          final JobBuilderFactory jbf,
                          final StepBuilderFactory sbf
        ) {

            TaskletStep step = sbf.get("hotFile-db")
                    .<Customer, Customer>chunk(1000)
                    .reader(hotFileReader())
                    .writer(hotJdbcWriter(ds))
                    .build();
            return jbf
                    .get("hot-job")
                    .incrementer(new RunIdIncrementer())
                    .start(step).build();

        }

        /**
         * 默认库job的 reader
         */
        @Bean
        public FlatFileItemReader<Customer> dfFileReader() {
            Resource resource = new PathResource("D:\\ideaProject\\tigger-common\\tigger-springboot\\src\\main\\resources\\static\\df.cvs");
            return new FlatFileItemReaderBuilder<Customer>()
                    .name("dfFile-reader")
                    .resource(resource)
                    .targetType(Customer.class)
                    .delimited().delimiter(",").names(new String[]{"custName", "custAddress", "custCity", "custState", "custCountry", "custContact", "custEmail"})
                    .build();
        }

        /**
         * 默认库job的writer
         */
        @Bean
        public JdbcBatchItemWriter<Customer> dfJdbcWriter(final DataSource ds) {

            return new JdbcBatchItemWriterBuilder<Customer>()
                    .dataSource(ds)
                    .sql("INSERT INTO customer(cust_name,cust_address,cust_city,cust_state,cust_country,cust_contact,cust_email) VALUES (:custName, :custAddress, :custCity, :custState, :custCountry, :custContact, :custEmail)")
                    .beanMapped()
                    .build();
        }

        /**
         * 热库job的reader
         */
        @Bean
        public FlatFileItemReader<Customer> hotFileReader() {
            Resource resource = new PathResource("D:\\ideaProject\\tigger-common\\tigger-springboot\\src\\main\\resources\\static\\hot.cvs");
            return new FlatFileItemReaderBuilder<Customer>()
                    .name("hotFile-reader")
                    .resource(resource)
                    .targetType(Customer.class)
                    .delimited().delimiter(",").names(new String[]{"custName", "custAddress", "custCity", "custState", "custCountry", "custContact", "custEmail"})
                    .build();
        }

        /**
         * 热库job的writer
         */
        @Bean
        public JdbcBatchItemWriter<Customer> hotJdbcWriter(final DataSource ds) {
            DataSource target;
            if (ds instanceof DynamicDruidDataSource) {
                Map<Object, DataSource> resolvedDataSources = ((DynamicDruidDataSource) ds).getResolvedDataSources();
                DataSource dataSource = resolvedDataSources.get(DynamicDataSouceType.HOT.getCode());
                if (dataSource != null) {
                    target = dataSource;
                } else {
                    target = ds;
                }
            } else {
                target = ds;
            }
            return new JdbcBatchItemWriterBuilder<Customer>()
                    .dataSource(target)
                    .sql("INSERT INTO customer(cust_name,cust_address,cust_city,cust_state,cust_country,cust_contact,cust_email) VALUES (:custName, :custAddress, :custCity, :custState, :custCountry, :custContact, :custEmail)")
                    .beanMapped()
                    .build();
        }
    }


    /**
     * elasticSearchbatchjob配置
     */
    @Configuration
    public static class MysqlToElasticSearchBatchJobConfig {

        /**
         * MYSQL 数据迁移到 Elasticsearch 的job
         */
        @Bean
        public Job esJob(final DataSource ds,
                         final ElasticsearchOperations operations,
                         final JobBuilderFactory jbf,
                         final StepBuilderFactory sbf
        ) {

            TaskletStep step = sbf.get("dfFile-db")
                    .<Customer, Customer>chunk(2000)
                    .reader(mysqlToEsReader(ds))
                    .writer(mysqlToEsWriter(operations))
                    .build();
            return jbf
                    .get("es-job")
                    .incrementer(new RunIdIncrementer())
                    .start(step).build();

        }


        /**
         * 默认库job的 reader
         */
        @Bean
        public JdbcCursorItemReader<Customer> mysqlToEsReader(final DataSource ds) {
            return new JdbcCursorItemReaderBuilder<Customer>()
                    .name("mysqlToEs-reader")
                    .dataSource(ds)
                    .sql("SELECT * from customer WHERE cust_id < ?")
                    .queryArguments(100)
                    .beanRowMapper(Customer.class)
                    // 设置读取的最大实例条数
//                    .maxItemCount(10)
                    .build();
        }

        /**
         * 默认库job的writer
         */
        @Bean
        public ElasticSearchBatchWriter<Customer> mysqlToEsWriter(final ElasticsearchOperations operations) {
            // es
            return new ElasticSearchBatchWriterBuilder<Customer>()
                    .template(operations)
                    .indexName("es-writer")
                    .targetClazz(Customer.class)
                    .build();

        }


    }

    /**
     * 分库分表数据迁移配置
     */
    @Configuration
    public static class ShardingDataMigrationBatchJobConfig {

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
            TaskletStep step = sbf.get("shardingDataMigrationBatchJob-setp")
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
}
