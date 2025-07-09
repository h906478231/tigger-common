package cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser;

import lombok.Data;

import java.util.Date;

/**
 * Class Description
 *
 * @author: caigq
 * @version: 1.0
 * @date: 2017/6/13 9:50
 */
@Data
public class WechatUserExtend {

    /**
     * 托管账号uin
     */
    private String uin;

    /**
     * 是否开启自动关键词回复
     */
    private Integer isAutoReply;
    /**
     * 是否自动添加好友，默认0不添加；1是，自动添加
     */
    private Integer isAutoAddNew;

    /**
     * 是否自动添加标签，默认0不添加；1是，自动添加
     */
    private Integer isAutoLable;

    /**
     * 是否开启自动问答(0:关闭 1:开启)
     */
    private Integer isAutoAnswer;

    /**
     * 每天自动通过好友数量限制
     */
    private Integer maxLimit;
    /**
     * 微信登陆帐号名
     */
    private String loginUserName;
    private Date addTime;
    private Boolean enableAutoAdd;


    public WechatUserExtend(WechatUser wechatUser) {
        this.uin = wechatUser.getUin();
        this.isAutoReply = 1;
        this.isAutoAddNew = 1;
        this.isAutoLable = 1;
        this.isAutoAnswer = 1;
        this.maxLimit = 10;
        this.loginUserName = wechatUser.getUserName();
        this.addTime = new Date();
        this.enableAutoAdd = true;
    }
}
