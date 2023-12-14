package cn.tigger.boot.core.spring_batch.biz.message;

import cn.hutool.core.util.IdUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;


/**
 * 历史消息基础类
 * <p>
 * 联系人历史消息: 发送者就是实际的发送者,接收者就是实际的接收者,没有fromMemberUserName
 * 群聊历史消息:
 *
 * @author tigger
 * 2022/5/31 17:53
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EsHistoryMessage {
    /**
     * 账号id,用于权限过滤
     */
    protected Integer adminUserId;

    /**
     * 企微号uin
     */
    protected String uin;
    protected String wechatUserName;
    /**
     * 联系人userName
     * 单聊： 好友userName
     * 群聊： 群id
     */
    protected String contactUserName;
    /**
     * 单聊or群聊：消息发送者id
     */
    protected String sender;
    /**
     * 单聊or群聊：发送人名称
     */
    protected String senderName;

    /**
     * 消息id
     */
    protected Long msgId;

    /**
     * 消息时间,精确到秒级别,msgTime相同可以根据msgId判断顺序
     */
    protected Long msgTime;

    /**
     * 消息类型以及子消息类型
     */
    protected Integer msgType;
    protected Integer appMsgType;

    /**
     * 消息发送者标识(测回消息-2，网页11，群发12，机器人自动回复13....)
     */
    protected Integer msgSourceCd;

    /**
     * 消息内容content
     */
    protected String content;


    /**
     * 资源相关
     */
    protected String fileName;
    protected Integer fileSize;
    protected String mediaId;
    protected String fileMd5;
    protected String url;
    /**
     * 消息msgKey，引用消息需要
     */
    protected String msgKey;

    // 冗余

    /**
     * 是否自己发送
     * 1)好友
     *  1.如果sender是自己则是自己发送
     * 2）群聊
     *  1.如果sender是自己则是自己发送
     *  2.
     */
    protected Boolean isOwnerSend;

    public EsHistoryMessage(Message it) {
        this.uin = "1993319684";
        this.wechatUserName = "wxid_x3htn88fio0d22";
        this.contactUserName = "wxid_isbo7527xoc522";
//        this.contactUserName = "wxid_rd4f9sold5jn12";
        this.sender = "wxid_isbo7527xoc522";
//        this.sender = "wxid_rd4f9sold5jn12";
        this.senderName = "test1";
        this.msgId = System.currentTimeMillis();
        this.msgTime = LocalDateTime.of(2023,1,15,0,0,0,0).toInstant(ZoneOffset.of("+8")).toEpochMilli();
        this.msgType = Integer.valueOf(it.getMsgType());
        this.appMsgType = it.getAppMsgType() == null ? null : Integer.valueOf(it.getAppMsgType());
        this.content = it.getContent();
        this.isOwnerSend = false;
        this.fileName = it.getFileName();
    }

}
