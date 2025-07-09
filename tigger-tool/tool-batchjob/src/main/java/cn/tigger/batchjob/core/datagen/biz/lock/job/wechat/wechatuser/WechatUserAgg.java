package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUserIpadMeta;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUserInfo;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUser;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUserExtend;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 托管账号agg
 *
 * @author tigger
 * 2025/6/15 19:19
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WechatUserAgg {
    private WechatUser wechatUser;
    private WechatUserExtend wechatUserExtend;
    private WechatUserInfo wechatUserInfo;
    private WechatUserIpadMeta wechatUserIpadMeta;
}
