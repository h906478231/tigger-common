package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.lastsession;

import cn.tigger.batchjob.autoconfigure.gendata.DataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.lastsession.LastContact;
import cn.tigger.redis.api.RedisApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 托管账号联系人/群聊 会话数据保存
 *
 * @author tigger
 * 2023/11/29 14:52
 **/
@Slf4j
@Component
public class WechatContactLastSessionDataSaveExecute implements DataSaveExecute<List<WechatContactLastSessionWrapper>> {


    private final RedisApi redisApi;

    public WechatContactLastSessionDataSaveExecute(RedisApi redisApi) {
        this.redisApi = redisApi;
    }

    @Override

    public void save(List<WechatContactLastSessionWrapper> lastContacts) {

        for (WechatContactLastSessionWrapper lastContact : lastContacts) {
            List<LastContact> externalList = lastContact.getExternalList();
            List<LastContact> innerList = lastContact.getInnerList();
            List<LastContact> roomList = lastContact.getRoomList();

            for (LastContact contact : externalList) {
                redisApi.zset(contact.getContactKey(), contact.getValue(), contact.getLastTime().getTime());
            }
            for (LastContact contact : innerList) {
                redisApi.zset(contact.getContactKey(), contact.getValue(), contact.getLastTime().getTime());
            }
            for (LastContact contact : roomList) {
                redisApi.zset(contact.getRoomKey(), contact.getValue(), contact.getLastTime().getTime());
            }
        }
    }

    @Override
    public Runnable init() {
        return null;
    }

}
