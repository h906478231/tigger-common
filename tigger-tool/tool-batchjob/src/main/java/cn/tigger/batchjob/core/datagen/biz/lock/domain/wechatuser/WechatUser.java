package cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.LockModel;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.io.Serializable;

/**
 *
 * @author tigger
 * 2023/11/29 14:48
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("wechat_user")
public class WechatUser implements Serializable, LockModel {

    private static final long serialVersionUID = -1614534679008503241L;

    /**
     * ID
     */
    private Integer wechatUserId;

    /**
     * 微信ID
     */
    private String uin;

    /**
     * 加密后的用户ID
     */
    private String userName;

    /**
     * 昵称
     */
    private String nickName;

    /**
     * 头像
     */
    private String headImgUrl;


    /**
     * 账号类型
     */
    private String verifyFlag;

    /**
     * 归属哪个帐号
     */
    private Integer adminUserId;

    /**
     * 登录状态 1是在线，0是离线
     */
    private Integer status = 1;

    private String serverId;
    private String childId;
    private String mqServerId;
    /**
     * 公司id
     */
    private String corpId;
    private Integer accountType;
}