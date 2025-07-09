package cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author tigger
 * 2025/6/15 19:28
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WechatUserInfo {
    private String UserName;
    private String corpId;
    private String HeadImgUrl;
    private String mqServerId;
    private Long Uin;
    private String NickName;
    /**
     * 中文, ipad
     */
    private String Protocol;
    private String childId;
    private Integer VerifyFlag;
    private String serverId;
}
