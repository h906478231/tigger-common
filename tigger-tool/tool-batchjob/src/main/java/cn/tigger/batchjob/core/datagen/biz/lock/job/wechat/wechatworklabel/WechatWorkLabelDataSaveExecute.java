package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatworklabel;

import cn.tigger.batchjob.autoconfigure.gendata.DataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.LockConstants;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatWorkLabel;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatWorkLabelContactRef;
import cn.tigger.batchjob.core.datagen.biz.lock.support.LockMapper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 企微号保存执行
 * @author tigger
 * 2023/11/29 14:52
 **/
@Slf4j
@Component
public class WechatWorkLabelDataSaveExecute implements DataSaveExecute<List<WechatWorkLabelWrapper>> {


    private final LockMapper dao;

    public WechatWorkLabelDataSaveExecute(LockMapper dao) {
        this.dao = dao;
    }

    @Override
    public void save(List<WechatWorkLabelWrapper> labelWrappers) {

        List<WechatWorkLabel> labelGroupList = new ArrayList<>();
        List<WechatWorkLabel> labelList = new ArrayList<>();
        List<WechatWorkLabelContactRef> labelRefList = new ArrayList<>();

        for (WechatWorkLabelWrapper labelWrapper : labelWrappers) {
            labelGroupList.addAll(labelWrapper.getLabelGroupList());
            labelList.addAll(labelWrapper.getLabelList());
            labelRefList.addAll(labelWrapper.getLabelRefList());
        }
//        ThreadPoolTaskExecutor executor = SpringUtil.getBean("commonExecutor", ThreadPoolTaskExecutor.class);
        ExecutorService executor = Executors.newCachedThreadPool();
        Lists.partition(labelGroupList, 500).forEach(list -> {
            dao.batchLabelGroupOrLabel(list, LockConstants.WECHAT_WORK_LABEL_TABLE_NAME);
        });
        Lists.partition(labelList, 500).forEach(wechatWorkLabels ->
                dao.batchLabelGroupOrLabel(wechatWorkLabels, LockConstants.WECHAT_WORK_LABEL_TABLE_NAME));

        int perSize = 5000;
        boolean addOneFlag = labelRefList.size() % perSize != 0;
        CountDownLatch latch = new CountDownLatch(labelRefList.size() / perSize + (addOneFlag ? 1 : 0));

        Lists.partition(labelRefList, perSize).forEach(list -> {
            executor.execute(() -> {
                dao.batchLabelRef(list, LockConstants.WECHAT_WORK_LABEL_CONTACT_REF_TABLE_NAME);
                log.info("dao.batchLabelRef(list)");
                latch.countDown();
            });
        });

        try {

            latch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        log.info("WechatWorkLabelDataSaveExecute over");
    }

    @Override
    public Runnable init() {
        return () -> {
            dao.initWechatWorkLabelTable(LockConstants.WECHAT_WORK_LABEL_TABLE_NAME);
            dao.initWechatWorkLabelRefTable(LockConstants.WECHAT_WORK_LABEL_CONTACT_REF_TABLE_NAME);
        };
    }

}
