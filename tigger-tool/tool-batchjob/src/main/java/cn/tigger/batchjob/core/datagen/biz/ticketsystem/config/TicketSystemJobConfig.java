package cn.tigger.batchjob.core.datagen.biz.ticketsystem.config;

import cn.tigger.batchjob.autoconfigure.gendata.GenDataItemReader;
import cn.tigger.batchjob.autoconfigure.gendata.GenDataItemWriter;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.TicketSystemContext;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.job.order.OrderDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.job.order.OrderReader;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.job.order.OrderWrapper;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.job.order.OrderWriter;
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
 * 工单系统job配置
 * @author tigger
 * 2024/3/13 9:28
 **/
@Slf4j
@Configuration
public class TicketSystemJobConfig {

    @Bean
    public Job ticketSystemJob(
            final JobBuilderFactory jbf,
            final StepBuilderFactory sbf,
            @Qualifier("orderReader") ItemReader<OrderWrapper> orderReader,
            @Qualifier("orderWriter") ItemWriter<OrderWrapper> orderWriter

    ) {

        TaskletStep createOrderStep = sbf.get("createOrderStep")
                .<OrderWrapper, OrderWrapper>chunk(500)
                .reader(orderReader)
                .writer(orderWriter)
                .build();

        return jbf
                .get("ticketSystemJob")
                .incrementer(new RunIdIncrementer())
                .start(createOrderStep)
                .build();

    }



    @Bean
    public GenDataItemReader<OrderWrapper, TicketSystemContext> orderReader(
    ) {
        return new OrderReader(new TicketSystemContext());
    }

    /**
     */
    @Bean
    public GenDataItemWriter<OrderWrapper> orderWriter(OrderDataSaveExecute execute) {
        return new OrderWriter(execute);
    }
}
