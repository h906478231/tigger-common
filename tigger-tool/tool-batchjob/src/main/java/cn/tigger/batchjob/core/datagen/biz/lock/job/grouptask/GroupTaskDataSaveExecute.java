package cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.GroupMessageTask;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.GroupMessageTaskDetail;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.GroupMessageTaskUinRef;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorp;
import cn.tigger.batchjob.core.datagen.biz.lock.support.LockMapper;
import cn.tigger.batchjob.core.datagen.common.DataSaveExecute;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 企微号保存执行
 * @author tigger
 * 2023/11/29 14:52
 **/
@Slf4j
@Component
public class GroupTaskDataSaveExecute implements DataSaveExecute<List<GroupTaskWrapper>> {


    private final LockMapper dao;

    public GroupTaskDataSaveExecute(LockMapper dao) {
        this.dao = dao;
    }

    @Override
    public void save(List<GroupTaskWrapper> groupTaskWrappers) {
        List<GroupMessageTask> taskList = new ArrayList<>();
        List<GroupMessageTaskDetail> taskDetailList = new ArrayList<>();
        List<GroupMessageTaskUinRef> refList = new ArrayList<>();
        for (GroupTaskWrapper groupTaskWrapper : groupTaskWrappers) {
            taskList.add(groupTaskWrapper.getTask());
            taskDetailList.addAll(groupTaskWrapper.getDetailList());
            refList.addAll(groupTaskWrapper.getUinRefList());
        }
        CompletableFuture<Void> taskF = CompletableFuture.runAsync(() -> {
            Lists.partition(taskList, 500).forEach(dao::batchGroupTask);
        });
        CompletableFuture<Void> taskDetailF = CompletableFuture.runAsync(() -> {
            Lists.partition(taskDetailList, 500).forEach(dao::batchGroupTaskDetail);
        });
        CompletableFuture<Void> taskUinRefF = CompletableFuture.runAsync(() -> {
            Lists.partition(refList, 500).forEach(dao::batchGroupTaskUinRef);
        });
        CompletableFuture.allOf(taskF, taskDetailF, taskUinRefF).join();
        log.info("GroupTaskDataSaveExecute save group task success");
    }


    @Override
    public Runnable init() {
        return () -> {
            dao.initGroupTaskTable();
            dao.initGroupTaskDetailTable();
            dao.initGroupTaskUinRefTable();
        };
    }

}
