package cn.tigger.batchjob.core.datagen.biz.lock.domain.message;

import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.message.WechatContactMessageDataSaveExecute;
import cn.tigger.elasticsearch.common.IndexEntity;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 好友历史消息message
 *
 * @author tigger
 * 2022/5/31 18:24
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class ContactHistoryMessage extends BaseHistoryMessage implements IndexEntity {


    public ContactHistoryMessage() {
        super();
    }

    @Override
    public ContactHistoryMessage build(JSONObject message) {
        super.build(message);
        return this;
    }

    @JsonIgnore
    @Override
    public String obtainIndex() {
        return WechatContactMessageDataSaveExecute.getMonthLevelSuffix(new Date(this.msgTime), WechatContactMessageDataSaveExecute.getMessageRecordIndex());
    }


    //    @Override
//    public ContactHistoryMessage buildByMessageRecord(MessageRecord message) {
//        super.buildByMessageRecord(message);
//        return this;
//    }
}
