package cn.tigger.boot.core.spring_batch;

import cn.tigger.boot.core.druid.dynamic_ds.DynamicDataSouceType;
import cn.tigger.boot.core.druid.dynamic_ds.DynamicDruidDataSource;
import cn.tigger.boot.domin.entity.Customer;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;

import javax.sql.DataSource;
import java.io.File;
import java.util.Map;

/**
 * @author tigger
 * 2023/3/2 20:00
 **/
@EnableBatchProcessing
@Configuration
public class BatchConfig {


    @Configuration
    public static class MysqlBatchJobConfig {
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

        @Bean
        public JdbcBatchItemWriter<Customer> dfJdbcWriter(final DataSource ds) {

            return new JdbcBatchItemWriterBuilder<Customer>()
                    .dataSource(ds)
                    .sql("INSERT INTO customer(cust_name,cust_address,cust_city,cust_state,cust_country,cust_contact,cust_email) VALUES (:custName, :custAddress, :custCity, :custState, :custCountry, :custContact, :custEmail)")
                    .beanMapped()
                    .build();
        }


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

}
