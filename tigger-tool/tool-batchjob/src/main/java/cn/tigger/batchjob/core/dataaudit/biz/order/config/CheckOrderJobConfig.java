package cn.tigger.batchjob.core.dataaudit.biz.order.config;

import cn.tigger.batchjob.core.dataaudit.biz.order.CheckOrderProcessor;
import cn.tigger.batchjob.core.dataaudit.biz.order.CheckOrderWriter;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderProcessorModel;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderWrapper;
import cn.tigger.batchjob.core.dataaudit.biz.order.listen.impl.CheckOrderJobExecutionListener;
import cn.tigger.batchjob.core.dataaudit.biz.order.properties.DataMigrateProperties;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 *
 * @author tigger
 * 2023/11/29 15:05
 **/
@Slf4j
@Configuration
public class CheckOrderJobConfig {


    @Bean
    public Job checkOrderJob(
            final JobBuilderFactory jbf,
            final StepBuilderFactory sbf,
            @Qualifier("checkOrderReader") ItemReader<CheckOrderWrapper> checkOrderReader,
            @Qualifier("checkOrderWriter") ItemWriter<CheckOrderProcessorModel> checkOrderWriter,
            DataMigrateProperties dataMigrateProperties
    ) {

        TaskletStep checkOrderStep = sbf.get("checkOrderStep")
                .<CheckOrderWrapper, CheckOrderProcessorModel>chunk(dataMigrateProperties.getChunkSize())
                .reader(checkOrderReader)
                .processor(new CheckOrderProcessor())
                .writer(checkOrderWriter)
                .build();

        return jbf
                .get("checkOrderJob")
                .validator(parameters -> {
                    // 参数校验
                })
//                .preventRestart()
                .incrementer(new RunIdIncrementer())
                .start(checkOrderStep)
                .listener(new CheckOrderJobExecutionListener())
                .build();

    }

    /**
     */
//    @Bean
//    public ItemReader<CheckOrderWrapper> checkOrderReader() {
//        return new CheckOrderReader();
//    }

    /**
     */
    @Bean
    public ItemWriter<CheckOrderProcessorModel> checkOrderWriter(ElasticsearchClient client) {
        return new CheckOrderWriter(client);
    }

}
