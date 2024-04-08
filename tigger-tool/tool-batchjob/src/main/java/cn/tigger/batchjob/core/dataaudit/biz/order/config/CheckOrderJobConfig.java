package cn.tigger.batchjob.core.dataaudit.biz.order.config;

import cn.hutool.extra.spring.SpringUtil;
import cn.tigger.batchjob.core.dataaudit.biz.order.CheckOrderDataSaveExecute;
import cn.tigger.batchjob.core.dataaudit.biz.order.CheckOrderProcessor;
import cn.tigger.batchjob.core.dataaudit.biz.order.CheckOrderWriter;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderWrapper;
import cn.tigger.batchjob.core.datagen.common.GenDataItemWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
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
            @Qualifier("checkOrderWriter") ItemWriter<String> checkOrderWriter
    ) {



        TaskletStep checkOrderStep = sbf.get("checkOrderStep")
                .<CheckOrderWrapper, String>chunk(100)
                .reader(checkOrderReader)
                .processor(new CheckOrderProcessor())
                .writer(checkOrderWriter)
                .build();


        return jbf
                .get("checkOrderJob")
                .incrementer(new RunIdIncrementer())
                .start(checkOrderStep)
                .listener(new JobExecutionListener() {
                    @Override
                    public void beforeJob(JobExecution jobExecution) {
                        log.info("beforeJob");
                    }

                    @Override
                    public void afterJob(JobExecution jobExecution) {
                        Job checkOrderJob = SpringUtil.getBean("checkOrderJob", Job.class);
                        JobLauncher jobLauncher = SpringUtil.getBean( JobLauncher.class);
                        JobParameters jobParameters = new JobParametersBuilder()
                                .addLong("offset", 10L)
                                .addLong("limit", 10L)
                                .toJobParameters();
                        try {
                            jobLauncher.run(checkOrderJob, jobParameters);
                        } catch (JobExecutionAlreadyRunningException e) {
                            throw new RuntimeException(e);
                        } catch (JobRestartException e) {
                            throw new RuntimeException(e);
                        } catch (JobInstanceAlreadyCompleteException e) {
                            throw new RuntimeException(e);
                        } catch (JobParametersInvalidException e) {
                            throw new RuntimeException(e);
                        }
                        log.info("afterJob");
                    }
                })
                .build();

    }

//    /**
//     */
//    @Bean
//    public ItemReader<CheckOrderWrapper> checkOrderReader() {
//        return new CheckOrderReader();
//    }

    /**
     */
    @Bean
    public GenDataItemWriter<String> checkOrderWriter(CheckOrderDataSaveExecute execute) {
        return new CheckOrderWriter(execute);
    }

}
