package cn.tigger.batchjob.core.datagen.biz.lock.domain;

import lombok.Data;

/**
 * 联系人类
 *
 * @author: caigq
 * @version: 1.0
 * @date: 2017/3/3 11:50
 */

@Data
public class WechatContact {


    private Integer wechatContactId;
    // 联系人归属微信号ID--对应的来源微信号在本系统的ID
    private Integer wechatUserId;
    // 微信ID
    private String uin;
    // 加密后的用户ID
    private String userName;
    // 昵称
    private String nickName;
    // 头像
    private String headImgUrl;
    /**
     * 备注
     */
    private String remarkName;


    // 账号类型
    private String verifyFlag;// 个人、群、订阅号
    // 是否已删除
    private Integer isDelete = 0;// 0未删除，1删除

    private String wechatUserName;// 微信号的username

    private String contactFlag;// 联系人的标识


    private String wechatUserUin;// 微信号的uin

    /**
     * 联系人企业id
     */
    private String corpId = "";

    /**
     * 是否是外部联系人 1外部 2内部 0-未知
     */
    private Integer isOutContact = 1;
    private Integer isCustomer = 1;

    /**
     * 添加好友来源
     */
    private Integer addFriendSource = 0;

    /**
     * 联系人外部id
     */
    private String externalUserId = "";
    private Boolean roomFlag = false;

}
