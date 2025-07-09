package cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author tigger
 * 2025/6/15 19:30
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WechatUserIpadMeta {
    private String deviceId;
    private String loginType;
    private String loginer;
    private Long uin;
    private String userName;
    private WechatUserInfo wechatUser;
}
