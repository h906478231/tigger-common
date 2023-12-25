package cn.tigger.batchjob.core.datagen.biz.lock.config;

import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatContact;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatUser;
import cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask.GroupTaskDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask.GroupTaskReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask.GroupTaskWrapper;
import cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask.GroupTaskWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.label.WechatWorkLabelDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.label.WechatWorkLabelReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.label.WechatWorkLabelWrapper;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.label.WechatWorkLabelWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorp;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorpDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorpReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorpWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactWrapper;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactWriter;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserWriter;
import cn.tigger.batchjob.core.datagen.common.GenDataItemReader;
import cn.tigger.batchjob.core.datagen.common.GenDataItemWriter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.repeat.RepeatContext;
import org.springframework.batch.repeat.exception.ExceptionHandler;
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
            @Qualifier("wechatUserReader") ItemReader<WechatUser> wechatUserReader,
            @Qualifier("wechatUserWriter") ItemWriter<WechatUser> wechatUserWriter,
            @Qualifier("wechatContactReader") ItemReader<WechatContactWrapper> wechatContactReader,
            @Qualifier("wechatContactWriter") ItemWriter<WechatContactWrapper> wechatContactWriter,
            @Qualifier("wechatCorpReader") ItemReader<WechatCorp> wechatCorpReader,
            @Qualifier("wechatCorpWriter") ItemWriter<WechatCorp> wechatCorpWriter,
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
                .<WechatUser, WechatUser>chunk(100)
                .reader(wechatUserReader)
                .writer(wechatUserWriter)
                .build();
        TaskletStep createWechatContactStep = sbf.get("createWechatContactStep")
                .<WechatContactWrapper, WechatContactWrapper>chunk(1)
                .reader(wechatContactReader)
                .writer(wechatContactWriter)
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
                .exceptionHandler(new ExceptionHandler() {
                    @Override
                    public void handleException(RepeatContext context, Throwable throwable) throws Throwable {
                        log.error("createWechatWorkLabelStep error: {}", ExceptionUtils.getStackTrace(throwable));
                    }
                })
                .build();

        return jbf
                .get("lockJob")
                .incrementer(new RunIdIncrementer())
                .start(createWechatCorpStep)
                .next(createWechatUserStep)
                .next(createWechatContactStep)
//                .next(createGroupTaskStep)
//                .next(createWechatWorkLabelStep)
                .build();

    }

    /**
     */
    @Bean
    public GenDataItemReader<WechatUser> wechatUserReader(
    ) {
        return new WechatUserReader(new LockContext());
    }

    /**
     */
    @Bean
    public GenDataItemWriter<WechatUser> wechatUserWriter(WechatUserDataSaveExecute execute) {
        return new WechatUserWriter(execute);
    }

    /**
     */
    @Bean
    public GenDataItemReader<WechatContactWrapper> wechatContactReader(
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
    public GenDataItemReader<WechatCorp> wechatCorpReader(
    ) {
        return new WechatCorpReader(new LockContext());
    }

    /**
     */
    @Bean
    public GenDataItemWriter<WechatCorp> wechatCorpWriter(WechatCorpDataSaveExecute execute) {
        return new WechatCorpWriter(execute);
    }

    @Bean
    public GenDataItemReader<GroupTaskWrapper> groupTaskReader(
    ) {
        return new GroupTaskReader(new LockContext());
    }

    @Bean
    public GenDataItemWriter<GroupTaskWrapper> groupTaskWriter(GroupTaskDataSaveExecute execute) {
        return new GroupTaskWriter(execute);
    }


    ///

    @Bean
    public GenDataItemReader<WechatWorkLabelWrapper> wechatWorkLabelReader() {
        return new WechatWorkLabelReader(new LockContext());
    }

    @Bean
    public GenDataItemWriter<WechatWorkLabelWrapper> wechatWorkLabelWriter(WechatWorkLabelDataSaveExecute execute) {
        return new WechatWorkLabelWriter(execute);
    }
}
