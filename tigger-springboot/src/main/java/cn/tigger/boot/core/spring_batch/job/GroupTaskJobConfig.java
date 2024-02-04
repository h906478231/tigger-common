package cn.tigger.boot.core.spring_batch.job;

import cn.tigger.boot.core.druid.dynamic_ds.DynamicDataSouceType;
import cn.tigger.boot.core.druid.dynamic_ds.DynamicDruidDataSource;
import cn.tigger.boot.core.spring_batch.biz.grouptask.GroupMessageTask;
import cn.tigger.boot.core.spring_batch.biz.grouptask.GroupTaskUinRefJobExecutionListener;
import cn.tigger.boot.core.spring_batch.biz.grouptask.UinRefBatchItemWriter;
import cn.tigger.boot.core.spring_batch.biz.grouptask.UinRefModel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 *
 * @author tigger
 * 2024/2/4 11:05
 **/

@Slf4j
@Configuration
public class GroupTaskJobConfig {


    /**
     * 群发任务uin迁移job
     */
    @Bean
    public Job groupTaskUinTransferJob(final JobBuilderFactory jbf,
                                       final StepBuilderFactory sbf,
                                       final GroupTaskUinRefJobExecutionListener listener,
                                       @Qualifier("groupTaskUinTransferReader") ItemReader<GroupMessageTask> reader,
                                       @Qualifier("groupTaskUinTransferWriter") ItemWriter<List<UinRefModel>> writer
    ) {

        TaskletStep step = sbf.get("groupTaskUinTransfer-step")
                .<GroupMessageTask, List<UinRefModel>>chunk(1000)
                .reader(reader)
                .processor((Function<? super GroupMessageTask, ? extends List<UinRefModel>>) t -> {
                    List<UinRefModel> refList = new ArrayList<>();
                    if (StringUtils.isBlank(t.getUins())) {
                        Map res = (Map) JSONObject.parse(t.getWechatContactUserNames());
                        for (Object o : res.keySet()) {
                            String uin = String.valueOf(o);
                            refList.add(new UinRefModel(t.getTaskId(), uin));
                        }

                    } else {
                        JSONArray jsonArray = JSON.parseArray(t.getUins());
                        String[] uins = jsonArray.toArray(new String[]{});
                        for (String uin : uins) {
                            refList.add(new UinRefModel(t.getTaskId(), uin));

                        }
                    }
                    return refList;
                })
                .writer(writer)
                .build();
        return jbf
                .get("groupTaskUinTransferJob")
                .incrementer(new RunIdIncrementer())
                .listener(listener)
                .start(step)
                .build();

    }

    /**
     * 热库job的reader
     */
    @StepScope
    @Bean
    public JdbcCursorItemReader<GroupMessageTask> groupTaskUinTransferReader(final DataSource ds,
                                                                             @Value("#{jobParameters[startId]}") String startId,
                                                                             @Value("#{jobParameters[endId]}") String endId
    ) {
        return new JdbcCursorItemReaderBuilder<GroupMessageTask>()
                .name("groupTaskUinTransfer-reader")
                .dataSource(ds)
//                    .sql("SELECT task_id, Wechat_Contact_User_Names, uins from group_message_task WHERE task_Id > " + startId + " AND task_Id <= " + endId)
                .sql("SELECT * FROM `ts_order_2310_9` WHERE create_time BETWEEN '2023-10-18 00:00:00' AND '2023-10-18 23:59:59' AND network_id = 1001")
//                    .queryArguments(100)
                .beanRowMapper(GroupMessageTask.class)
                // 设置读取的最大实例条数
//                    .maxItemCount(10)
                .build();

    }

    /**
     * 热库job的writer
     */
    @Bean
    public ItemWriter<List<UinRefModel>> groupTaskUinTransferWriter(final DataSource ds) {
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
        return new UinRefBatchItemWriter(ds);
//            return new JdbcBatchItemWriterBuilder<List<UinRefModel>>()
//                    .dataSource(target)
//                    .sql("INSERT INTO group_message_task_uin_ref(Task_Id,uin) VALUES (:taskId, :uin)")
//                    .beanMapped()
//                    .build();
    }
}
