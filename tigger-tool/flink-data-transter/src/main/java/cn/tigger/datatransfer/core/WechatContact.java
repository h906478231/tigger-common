package cn.tigger.datatransfer.core;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Objects;

/**
 * 联系人类
 *
 * @author: caigq
 * @version: 1.0
 * @date: 2017/3/3 11:50
 */

@Data
public class WechatContact {

    /**
     * 分配的sourceType
     */
    private static final Integer ALLOC_SOURCE_TYPE = 2;

    // 系统ID
    private Long wechatContactId;
    // 联系人归属微信号ID--对应的来源微信号在本系统的ID
    private Long wechatUserId;
    // 微信ID
    private String uin;
    // 加密后的用户ID
    private String userName;
    // 昵称
    private String nickName;
    // 头像
    private String headImgUrl;
    // 备注名
    private String remarkName;
    // 拼音
    private String pYInitial;
    // 昵称拼音全拼
    private String pYQuanPin;
    // 备注拼音
    private String remarkPYInitial;
    // 备注拼音全拼
    private String remarkPYQuanPin;
    // 性别
    private String sex;
    // 账号类型
    private String verifyFlag;// 个人、群、订阅号
    // 是否已删除
    private Integer isDelete = 0;// 0未删除，1删除
    private Integer isSaving;// 1代办，0未代办
    // 群成员数量
    private Integer memberCount;
    // 分组ID
    private Long groupId;
    private String wechatUserName;// 微信号的username
    // 别名
    private String alias;

    private String contactFlag;// 联系人的标识

    private String province;// 省份

    private String city;// 市区

    private String op;// 置顶

    private String wechatUserUin;// 微信号的uin
    private Integer chatRoomSettings;// 0:默认；1：提醒不接收；2：屏蔽

    private Integer contactType;// 0正常接收；1:免打扰

    private String seq;// 头像的标识，字符串

    private String v1;

    /**
     * 联系人企业id
     */
    private String corpId = "";

    /**
     * 联系人手机号
     */
    private String mobile = "";

    /**
     * 联系人描述
     */
    private String desc = "";

    /**
     * 是否是外部联系人 1外部 2内部 0-未知
     */
    private Integer isOutContact = 0;

    /**
     * 添加好友来源
     */
    private Integer addFriendSource = 0;

    /**
     * 来源 1-共享 2-分配，普通好友为空
     */
    private Integer sourceType;

    /**
     * 备注公司
     */
    private String remarkCorp = "";
    /**
     * 联系人的标签 逗号隔开
     */
    private String labelLists;
    /**
     * 群主id (当联系人是群主时返回)
     */
    private String chatRoomOwner;
    /**
     * 所属企微号是否是群管理员（只有群聊有用）
     */
    private Boolean isOwner;
    /**
     * 所属企微号是否是群主（ 只有群聊有用）
     */
    private Boolean isAdmin;
    /**
     * 是否是客户群（目前只有群聊有用）
     */
    private Boolean isCustomer;

    /**
     * 联系人unionId
     */
    private String unionId;

    /**
     * 联系人外部id
     */
    private String externalUserId = "";

    /**
     * 添加时间
     */
    private Date createTime;
    /**
     * 最近阅读时间
     */
    private Date lastReadTime;

}
