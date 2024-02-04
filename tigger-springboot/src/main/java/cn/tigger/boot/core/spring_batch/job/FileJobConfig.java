package cn.tigger.boot.core.spring_batch.job;

import cn.tigger.boot.core.druid.dynamic_ds.DynamicDataSouceType;
import cn.tigger.boot.core.druid.dynamic_ds.DynamicDruidDataSource;
import cn.tigger.boot.domin.entity.Customer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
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
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;

import javax.sql.DataSource;
import java.util.Map;

/**
 *
 * @author tigger
 * 2024/2/4 11:03
 **/
@Slf4j
@Configuration
public class FileJobConfig {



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
