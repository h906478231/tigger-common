package cn.tigger.boot.core.spring_batch;

import cn.tigger.boot.domin.entity.Customer;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.job.SimpleJob;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.boot.autoconfigure.batch.BasicBatchConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;

import javax.sql.DataSource;
import java.io.File;

/**
 * @author tigger
 * 2023/3/2 20:00
 **/
@EnableBatchProcessing
@Configuration
public class BatchConfig {

    @Bean
    FlatFileItemReader<Customer> fileReader() {
        Resource resource = new PathResource("D:\\ideaProject\\tigger-common\\tigger-springboot\\src\\main\\resources\\static\\xxx.cvs");
        return new FlatFileItemReaderBuilder<Customer>()
                .name("file-reader")
                .resource(resource)
                .targetType(Customer.class)
                .delimited().delimiter(",").names(new String[]{"custName", "custAddress", "custCity", "custState", "custCountry", "custContact", "custEmail"})
                .build();
    }

    @Bean
    JdbcBatchItemWriter<Customer> jdbcWriter(DataSource ds) {

        return new JdbcBatchItemWriterBuilder<Customer>()
                .dataSource(ds)
                .sql("INSERT INTO customer(cust_name,cust_address,cust_city,cust_state,cust_country,cust_contact,cust_email) VALUES (:custName, :custAddress, :custCity, :custState, :custCountry, :custContact, :custEmail)")
                .beanMapped()
                .build();
    }


    @Bean
    public Job job(BasicBatchConfigurer configurer,
                         ItemReader<? extends Customer> ir,
                         ItemWriter<? super Customer> iw) {
        JobBuilderFactory jbf = new JobBuilderFactory(configurer.getJobRepository());
        StepBuilderFactory sbf = new StepBuilderFactory(configurer.getJobRepository(), configurer.getTransactionManager());
        TaskletStep step = sbf.get("file-db")
                .<Customer, Customer>chunk(1000)
                .reader(ir)
                .writer(iw)
                .build();
        return jbf
                .get("etl")
                .incrementer(new RunIdIncrementer())
                .start(step).build();

    }

    public static void main(String[] args) {

        new PathResource("D:\\ideaProject\\tigger-common\\tigger-springboot\\src\\main\\resources\\static\\xxx.cvs");
        FileSystemResource resource = new FileSystemResource(new File("/tigger-common/tigger-springboot/xxx.cvs").getAbsolutePath());

        System.out.println("resource = " + resource.getFilename());
    }

}
