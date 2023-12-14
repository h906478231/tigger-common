package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatContact;
import cn.tigger.batchjob.core.datagen.biz.lock.support.LockMapper;
import cn.tigger.batchjob.core.datagen.common.DataSaveExecute;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 企微号保存执行
 * @author tigger
 * 2023/11/29 14:52
 **/
@Component
public class WechatContactDataSaveExecute implements DataSaveExecute<List<WechatContact>> {


    private final LockMapper dao;

    public WechatContactDataSaveExecute(LockMapper dao) {
        this.dao = dao;
    }

    @Override
    public void save(List<WechatContact> wechatContacts) {
        Lists.partition(wechatContacts, 500).forEach(dao::batchWechatContact);
    }

    @Override
    public Runnable init() {
        return dao::initUserTable;
    }

}
