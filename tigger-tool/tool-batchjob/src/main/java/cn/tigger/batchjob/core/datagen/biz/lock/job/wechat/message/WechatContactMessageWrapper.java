package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.message;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.message.ContactHistoryMessage;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.message.ContactRoomHistoryMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 消息包装类
 *
 * @author tigger
 * 2025/6/17 16:02
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WechatContactMessageWrapper {

    private List<ContactHistoryMessage> messages;
    private List<ContactRoomHistoryMessage> roomMessages;
}
