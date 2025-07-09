package cn.tigger.batchjob.core.datagen.biz.lock.config;

import cn.tigger.batchjob.autoconfigure.reader.GenDataItemReader;
import cn.tigger.batchjob.autoconfigure.write.GenDataItemWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask.GroupTaskDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask.GroupTaskReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask.GroupTaskWrapper;
import cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask.GroupTaskWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.lastsession.WechatContactLastSessionDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.lastsession.WechatContactLastSessionReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.lastsession.WechatContactLastSessionWrapper;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.lastsession.WechatContactLastSessionWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.message.WechatContactMessageDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.message.WechatContactMessageReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.message.WechatContactMessageWrapper;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.message.WechatContactMessageWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorp;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorpDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorpReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorpWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactWrapper;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserAgg;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatworklabel.WechatWorkLabelDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatworklabel.WechatWorkLabelReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatworklabel.WechatWorkLabelWrapper;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatworklabel.WechatWorkLabelWriter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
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
public class LockJobConfig {


    @Bean
    public Job lockJob(
            final JobBuilderFactory jbf,
            final StepBuilderFactory sbf,
            @Qualifier("wechatCorpReader") ItemReader<WechatCorp> wechatCorpReader,
            @Qualifier("wechatCorpWriter") ItemWriter<WechatCorp> wechatCorpWriter,
            @Qualifier("wechatUserReader") ItemReader<WechatUserAgg> wechatUserReader,
            @Qualifier("wechatUserWriter") ItemWriter<WechatUserAgg> wechatUserWriter,
            @Qualifier("wechatContactReader") ItemReader<WechatContactWrapper> wechatContactReader,
            @Qualifier("wechatContactWriter") ItemWriter<WechatContactWrapper> wechatContactWriter,
            @Qualifier("wechatContactLastSessionReader") ItemReader<WechatContactLastSessionWrapper> wechatContactLastSessionReader,
            @Qualifier("wechatContactLastSessionWriter") ItemWriter<WechatContactLastSessionWrapper> wechatContactLastSessionWriter,
            @Qualifier("wechatContactMessageReader") ItemReader<WechatContactMessageWrapper> wechatContactMessageReader,
            @Qualifier("wechatContactMessageWriter") ItemWriter<WechatContactMessageWrapper> wechatContactMessageWriter,
            @Qualifier("groupTaskReader") ItemReader<GroupTaskWrapper> groupTaskReader,
            @Qualifier("groupTaskWriter") ItemWriter<GroupTaskWrapper> groupTaskWriter,
            @Qualifier("wechatWorkLabelReader") ItemReader<WechatWorkLabelWrapper> wechatWorkLabelReader,
            @Qualifier("wechatWorkLabelWriter") ItemWriter<WechatWorkLabelWrapper> wechatWorkLabelWriter
    ) {

        TaskletStep createWechatCorpStep = sbf.get("createWechatCorpStep")
                .<WechatCorp, WechatCorp>chunk(500)
                .reader(wechatCorpReader)
                .writer(wechatCorpWriter)
                .build();

        TaskletStep createWechatUserStep = sbf.get("createWechatUserStep")
                .<WechatUserAgg, WechatUserAgg>chunk(100)
                .reader(wechatUserReader)
                .writer(wechatUserWriter)
                .build();
        TaskletStep createWechatContactStep = sbf.get("createWechatContactStep")
                .<WechatContactWrapper, WechatContactWrapper>chunk(1)
                .reader(wechatContactReader)
                .writer(wechatContactWriter)
                .build();
        TaskletStep createWechatContactLastSessionStep = sbf.get("createWechatContactLastSessionStep")
                .<WechatContactLastSessionWrapper, WechatContactLastSessionWrapper>chunk(1)
                .reader(wechatContactLastSessionReader)
                .writer(wechatContactLastSessionWriter)
                .build();
        TaskletStep createWechatContactMessageStep = sbf.get("createWechatContactMessageStep")
                .<WechatContactMessageWrapper, WechatContactMessageWrapper>chunk(1)
                .reader(wechatContactMessageReader)
                .writer(wechatContactMessageWriter)
                .build();

        TaskletStep createGroupTaskStep = sbf.get("createGroupTaskStep")
                .<GroupTaskWrapper, GroupTaskWrapper>chunk(500)
                .reader(groupTaskReader)
                .writer(groupTaskWriter)
                .build();


        TaskletStep createWechatWorkLabelStep = sbf.get("createWechatWorkLabelStep")
                .<WechatWorkLabelWrapper, WechatWorkLabelWrapper>chunk(500)
                .reader(wechatWorkLabelReader)
                .writer(wechatWorkLabelWriter)
                .exceptionHandler((context, throwable) -> log.error("createWechatWorkLabelStep error: {}",
                        ExceptionUtils.getStackTrace(throwable)))
                .build();

        return jbf
                .get("lockJob")
                .incrementer(new RunIdIncrementer())
                .start(createWechatCorpStep)
                .next(createWechatUserStep)
                .next(createWechatContactStep)
                .next(createWechatContactLastSessionStep)
                .next(createWechatContactMessageStep)
//                .next(createGroupTaskStep)
//                .next(createWechatWorkLabelStep)
                .build();

    }

    /**
     */
    @Bean
    public GenDataItemReader<WechatCorp, LockContext> wechatCorpReader(
    ) {
        return new WechatCorpReader(new LockContext());
    }

    /**
     */
    @Bean
    public GenDataItemWriter<WechatCorp> wechatCorpWriter(WechatCorpDataSaveExecute execute) {
        return new WechatCorpWriter(execute);
    }


    /**
     */
    @Bean
    public GenDataItemReader<WechatUserAgg, LockContext> wechatUserReader(
    ) {
        return new WechatUserReader(new LockContext());
    }

    /**
     */
    @Bean
    public GenDataItemWriter<WechatUserAgg> wechatUserWriter(WechatUserDataSaveExecute execute) {
        return new WechatUserWriter(execute);
    }

    /**
     */
    @Bean
    public GenDataItemReader<WechatContactWrapper, LockContext> wechatContactReader(
    ) {
        return new WechatContactReader(new LockContext());
    }

    /**
     */
    @Bean
    public GenDataItemWriter<WechatContactWrapper> wechatContactWriter(WechatContactDataSaveExecute execute) {
        return new WechatContactWriter(execute);
    }

    /**
     */
    @Bean
    public GenDataItemReader<WechatContactLastSessionWrapper, LockContext> wechatContactLastSessionReader(
    ) {
        return new WechatContactLastSessionReader(new LockContext());
    }

    /**
     */
    @Bean
    public GenDataItemWriter<WechatContactLastSessionWrapper> wechatContactLastSessionWriter(WechatContactLastSessionDataSaveExecute execute) {
        return new WechatContactLastSessionWriter(execute);
    }


    /**
     */
    @Bean
    public GenDataItemReader<WechatContactMessageWrapper, LockContext> wechatContactMessageReader(
    ) {
        return new WechatContactMessageReader(new LockContext());
    }

    /**
     */
    @Bean
    public GenDataItemWriter<WechatContactMessageWrapper> wechatContactMessageWriter(WechatContactMessageDataSaveExecute execute) {
        return new WechatContactMessageWriter(execute);
    }




    @Bean
    public GenDataItemReader<GroupTaskWrapper, LockContext> groupTaskReader(
    ) {
        return new GroupTaskReader(new LockContext());
    }

    @Bean
    public GenDataItemWriter<GroupTaskWrapper> groupTaskWriter(GroupTaskDataSaveExecute execute) {
        return new GroupTaskWriter(execute);
    }


    ///

    @Bean
    public GenDataItemReader<WechatWorkLabelWrapper, LockContext> wechatWorkLabelReader() {
        return new WechatWorkLabelReader(new LockContext());
    }

    @Bean
    public GenDataItemWriter<WechatWorkLabelWrapper> wechatWorkLabelWriter(WechatWorkLabelDataSaveExecute execute) {
        return new WechatWorkLabelWriter(execute);
    }
}
