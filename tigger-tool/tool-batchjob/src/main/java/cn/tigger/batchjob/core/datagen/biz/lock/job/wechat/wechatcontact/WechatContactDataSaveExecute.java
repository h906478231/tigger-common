package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact;

import cn.tigger.batchjob.autoconfigure.gendata.DataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatContact;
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
public class WechatContactDataSaveExecute implements DataSaveExecute<List<WechatContactWrapper>> {


    private final LockMapper dao;

    public WechatContactDataSaveExecute(LockMapper dao) {
        this.dao = dao;
    }

    @Override

    public void save(List<WechatContactWrapper> wechatContactWrappers) {
        List<WechatContact> batchList = new ArrayList<>();
        for (WechatContactWrapper wechatContactWrapper : wechatContactWrappers) {
            log.info("WechatContactDataSaveExecute corpIndex: {}, userIndex: {}, dataSize: {}",  wechatContactWrapper.getCorpIndex(), wechatContactWrapper.getUserIndex(), wechatContactWrapper.getContactList().size());
            batchList.addAll(wechatContactWrapper.getContactList());
        }


        ExecutorService executor = Executors.newCachedThreadPool();
        int perSize = 5000;
        boolean addOneFlag = batchList.size() % perSize != 0;
        CountDownLatch latch = new CountDownLatch(batchList.size() / perSize + (addOneFlag ? 1 : 0));

        Lists.partition(batchList, perSize).forEach(list -> {
            executor.execute(() -> {
                dao.batchWechatContact(list);
                latch.countDown();
            });
        });

        try {

            latch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Runnable init() {
        return dao::initUserTable;
    }

}
