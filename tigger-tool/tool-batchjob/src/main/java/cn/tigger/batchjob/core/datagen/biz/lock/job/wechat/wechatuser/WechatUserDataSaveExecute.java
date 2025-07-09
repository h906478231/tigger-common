package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser;

import cn.tigger.batchjob.autoconfigure.gendata.DataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUser;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUserIpadMeta;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUserInfo;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUserExtend;
import cn.tigger.batchjob.core.datagen.biz.lock.support.LockMapper;
import cn.tigger.redis.api.RedisApi;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 企微号保存执行
 * @author tigger
 * 2023/11/29 14:52
 **/
@Component
public class WechatUserDataSaveExecute implements DataSaveExecute<List<WechatUserAgg>> {

    private final LockMapper dao;
    private final RedisApi redisApi;

    public WechatUserDataSaveExecute(LockMapper dao, RedisApi redisApi) {
        this.dao = dao;
        this.redisApi = redisApi;
    }

    @Override
    public void save(List<WechatUserAgg> wechatUserAggs) {

        // 1.插入wechatUser
        Lists.partition(wechatUserAggs.stream().map(WechatUserAgg::getWechatUser).collect(Collectors.toList()), 500).forEach(dao::batchWechatUser);

        // 2.插入wechat_user_extend
        Lists.partition(wechatUserAggs.stream().map(WechatUserAgg::getWechatUserExtend).collect(Collectors.toList()), 500).forEach(dao::batchWechatUserExtend);

        // 3.插入redis [UIN]:wechatUser:iPadMeta
        List<WechatUserIpadMeta> wechatUserIpadMeta = wechatUserAggs.stream().map(WechatUserAgg::getWechatUserIpadMeta).collect(Collectors.toList());
        for (WechatUserIpadMeta userIpadMeta : wechatUserIpadMeta) {
            String key = userIpadMeta.getUin() + ":wechatUser:iPadMeta";
            redisApi.set(key, JSONObject.toJSONString(userIpadMeta));
        }

        // 4.插入redis [UIN]:wechatUser:userInfo
        List<WechatUserInfo> wechatUserInfos = wechatUserAggs.stream().map(WechatUserAgg::getWechatUserInfo).collect(Collectors.toList());
        for (WechatUserInfo wechatUserInfo : wechatUserInfos) {
            String key = wechatUserInfo.getUin() + ":wechatUser:userInfo";
            redisApi.set(key, JSONObject.toJSONString(wechatUserInfo));
        }
    }

    @Override
    public Runnable init() {
//        dao::initUserTable
        return null;
    }

}
