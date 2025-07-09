package cn.tigger.batchjob.core.datagen.biz.lock.domain.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 联系人消息
 *
 * @author tigger
 * 2025/6/16 20:52
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WechatContactMessage {

    private Integer Status; // 状态
    private Long CreateTime; // 创建时间（毫秒级时间戳）
    private String appInfo; // 应用信息标识
    private String NewMsgId; // 新消息ID
    private Integer msgSourceCd; // 消息来源编码
    private Integer MsgType; // 消息类型
    private String ToUserName; // 接收者用户名
    private MediaId mediaId; // 媒体ID（包含嵌套JSON结构）
    private Integer ImgStatus; // 图片状态
    private Integer L1MsgType; // 一级消息类型
    private String wechatUserName; // 微信用户名
    private String MsgId; // 消息唯一标识ID
    private String PushContent; // 推送内容
    private String ImgBuf; // 图像缓冲区数据（当前为空字符串）
    private String Content; // 消息内容
    private String FromUserName; // 发送者用户名
    private Long Uin; // 用户唯一标识（UIN）
    private Boolean isHistory; // 是否为历史消息
    private Integer seq; // 序列号

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MediaId {
        private String appInfo;
        private Content content;
        /**
         *  0
         */
        private Integer contentType;
        private ExtraContent extraContent;
        private Integer messageType = 0;
        private Long receiver;
        private Long receivingTime;
        private String referAppInfo = "";
        private Integer referServerId = 0;
        private Long roomId = 0L;
        private Boolean roomMsg = false;
        private Long sendTime;
        private Long sender;
        private String senderName = "";
        private Integer seq;
        private Integer serverId;

        // Getters and Setters
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Content {
        private String content = "默认话术:" + new Date().getTime();
        /**
         * TEXT
         */
        private String contentType = "TEXT";
        private List<String> atList = new ArrayList<>();

        // Getters and Setters
    }

//    @Data
//    @NoArgsConstructor
//    @AllArgsConstructor
//    public static class Msg {
//        private Content content;
//        private Integer contentType;
//
//        // Getters and Setters
//    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExtraContent {
        private Boolean isHistoryMsg = false;
        private Boolean isMassMsg = false;

        // Getters and Setters
    }

}
