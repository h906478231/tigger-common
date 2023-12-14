package cn.tigger.boot.core.spring_batch.biz.message;

import lombok.Data;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.util.Date;

/**
 * 微信消息类
 *
 * @author : caigq
 * @version : 1.0
 * @date : 2017/3/6 10:24
 */
@Data
public class Message {

    private Integer messageId;

    private String msgId;

    private String content;

    private String fromUserName;

    private String fromUserCnName;

    private String toUserName;

    private String toUserCnName;

    private String msgType;

    private Date createTime;

    private Integer wechatUserId;

    private Integer sendStatus;

    private Integer readStatus;

    private Integer ownerUserId;

    private String appMsgType;

    private String fileName;

    private String fileSize;

    private String mediaId;

    private String fileMd5;

    private String userRecId;

    private String uin;

    private Integer taskId;

    private Integer msgSourceCd;

    private Integer fromUserId;

    private Integer toUserId;

    private String url;

    private Integer shareAdminUserId;
}
