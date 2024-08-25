package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser;

import cn.tigger.batchjob.autoconfigure.gendata.DataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatUser;
import cn.tigger.batchjob.core.datagen.biz.lock.support.LockMapper;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 企微号保存执行
 * @author tigger
 * 2023/11/29 14:52
 **/
@Component
public class WechatUserDataSaveExecute implements DataSaveExecute<List<WechatUser>> {

    private final LockMapper dao;

    public WechatUserDataSaveExecute(LockMapper dao) {
        this.dao = dao;
    }

    @Override
    public void save(List<WechatUser> wechatUsers) {
        Lists.partition(wechatUsers, 500).forEach(dao::batchWechatUser);
    }

    @Override
    public Runnable init() {
        return dao::initUserTable;
    }

}
