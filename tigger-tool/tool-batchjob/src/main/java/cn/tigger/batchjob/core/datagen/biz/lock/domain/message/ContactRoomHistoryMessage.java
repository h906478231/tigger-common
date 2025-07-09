package cn.tigger.batchjob.core.datagen.biz.lock.domain.message;

import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.message.WechatContactMessageDataSaveExecute;
import cn.tigger.batchjob.utils.JSONUtils;
import cn.tigger.elasticsearch.common.IndexEntity;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 群历史消息message
 *
 * @author hu
 * 2022/5/31 18:24
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
public class ContactRoomHistoryMessage extends BaseHistoryMessage implements IndexEntity {


    /**
     * 群消息发送者
     */
    protected String fromMember;
    protected FromMemberInfo fromMemberInfo;

    public ContactRoomHistoryMessage() {
        super();
    }

    @Override
    public ContactRoomHistoryMessage build(JSONObject message) {
        super.build(message);
        this.fromMember = JSONUtils.getString(message, "fromMemberUserName");
        this.fromMemberInfo = new FromMemberInfo(message);
        return this;
    }

    @JsonIgnore
    @Override
    public String obtainIndex() {
        return WechatContactMessageDataSaveExecute.getMonthLevelSuffix(new Date(this.msgTime), WechatContactMessageDataSaveExecute.getRoomMessageRecordIndex());
    }


    //    @Override
//    public ContactRoomHistoryMessage buildByMessageRecord(MessageRecord message) {
//        super.buildByMessageRecord(message);
//        this.fromMember = message.getFromMemberUserName();
//        this.fromMemberInfo = new FromMemberInfo();
//        return this;
//    }
}
