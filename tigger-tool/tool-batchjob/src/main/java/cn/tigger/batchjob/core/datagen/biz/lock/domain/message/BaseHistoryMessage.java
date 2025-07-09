package cn.tigger.batchjob.core.datagen.biz.lock.domain.message;

import cn.hutool.core.util.StrUtil;
import cn.tigger.batchjob.utils.JSONUtils;
import cn.tigger.elasticsearch.common.IndexEntity;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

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
public abstract class BaseHistoryMessage implements IndexEntity {

    protected Long msgId;
    /**
     * 长时间后才撤回员工的消息,会下发appInfo而不是msgId
     */
    protected String appInfo;
    /**
     * 消息时间,精确到秒级别,msgTime相同可以根据msgId判断顺序
     */
    protected Long msgTime;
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
     * 企微号昵称
     */
    protected String wechatUserNickName;
    /**
     * 联系人
     */
    protected String contactName;

    /**
     * 消息发送者标识(网页11，群发12，机器人自动回复13....)
     */
    protected Integer msgSourceCd;


    /**
     * 接收者
     */
    protected String to;
    protected ToInfo toInfo;

    /**
     * 发送者
     */
    protected String from;
    protected FromInfo fromInfo;


    protected String msgType;
    protected String appMsgType;

    /**
     * 消息内容
     */
    protected String content;
    // 资源文件
    protected String url;
    protected String fileName;
    protected Integer fileSize;

    /**
     * 协办成员ID
     */
    protected Long shareAdminUserId;

    /**
     * 构建实体
     *
     * @param message
     * @return
     */
    protected BaseHistoryMessage build(JSONObject message) {
        this.adminUserId = JSONUtils.getInteger(message, "loginer");
        this.msgId = JSONUtils.getLong(message, "msgId");
        this.appInfo = JSONUtils.getString(message, "appInfo", StrUtil.EMPTY);

        this.msgTime = JSONUtils.getLong(message, "createTime");
        this.uin = JSONUtils.getString(message, "uin");
        this.wechatUserName = JSONUtils.getString(message, "wechatUserName");

        this.wechatUserNickName = JSONUtils.getString(message, "wechatUserNickName");
        this.msgSourceCd = JSONUtils.getInteger(message, "msgSourceCd");

        this.to = JSONUtils.getString(message, "toUserName");
        this.toInfo = new ToInfo(StrUtil.EMPTY, StrUtil.EMPTY);

        this.from = JSONUtils.getString(message, "fromUserName");
        this.fromInfo = new FromInfo(StrUtil.EMPTY, StrUtil.EMPTY);

        this.contactName = String.valueOf(this.wechatUserName).equals(this.to) ? this.from : this.to;

        this.msgType = JSONUtils.getString(message, "msgType");
        this.appMsgType = JSONUtils.getString(message, "appMsgType", StrUtil.EMPTY);

        this.content = JSONUtils.getString(message, "content");
        this.url = JSONUtils.getString(message, "url");
        this.fileName = StrUtil.EMPTY.equals(JSONUtils.getString(message, "fileName")) ? null :
                JSONUtils.getString(message, "fileName");
        this.fileSize = JSONUtils.getInteger(message, "fileSize");
        this.shareAdminUserId = JSONUtils.getLong(message, "shareAdminUserid");
        return this;
    }

    //    /**
    //     * 构建实体
    //     *
    //     * @param message
    //     * @return
    //     */
    //    public BaseHistoryMessage buildByMessageRecord(MessageRecord message) {
    //        this.msgId = Long.valueOf(message.getMsgId());
    //        this.appInfo = message.getAppInfo();
    //
    //        this.msgTime = message.getCreateTime().getTime();
    //        this.uin = message.getUin();
    //        this.wechatUserName = WeWorkUtil.getWechatUserName(JSONObject.parseObject(JSONObject.toJSONString(message)));
    //        this.msgSourceCd = message.getMsgSourceCd();
    //
    //        this.to = message.getToUserName();
    //        this.from = message.getFromUserName();
    //        this.contactName = String.valueOf(this.wechatUserName).equals(this.to) ? this.from : this.to;
    //
    //        this.msgType = String.valueOf(message.getMsgType());
    //        this.appMsgType = message.getAppMsgType() == null ? StringUtils.EMPTY : message.getAppMsgType();
    //
    //        this.content = message.getContent();
    //        this.url = message.getUrl();
    //        this.fileName = message.getFileName();
    //        this.fileSize = message.getFileSize() != null ? Integer.valueOf(message.getFileSize()) : null;
    //        return this;
    //    }

    /**
     * 设置接收者和发送者的昵称
     *
     * @param uinNickName     企微号昵称
     * @param contactNickName 好友昵称
     */
    public void setFromAndToInfo(String uinNickName, String contactNickName) {
        if (getFrom().equals(getUin())) {
            setFromInfo(new FromInfo(uinNickName, uinNickName));
            setToInfo(new ToInfo(contactNickName, contactNickName));
        } else {
            setFromInfo(new FromInfo(contactNickName, contactNickName));
            setToInfo(new ToInfo(uinNickName, uinNickName));
        }
    }

    /**
     * 是否自己发送的消息
     *
     * @return
     */
    public boolean isSelfSend() {
        return StringUtils.equals(this.wechatUserName, this.from);
    }

    @JsonIgnore
    @Override
    public String obtainId() {
        return this.uin + "_" + this.msgId;
    }

}
