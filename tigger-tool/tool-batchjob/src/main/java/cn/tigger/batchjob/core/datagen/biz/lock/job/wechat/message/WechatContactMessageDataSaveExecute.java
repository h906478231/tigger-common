package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.message;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.tigger.batchjob.autoconfigure.gendata.DataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.message.ContactHistoryMessage;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.message.ContactRoomHistoryMessage;
import cn.tigger.elasticsearch.api.ElasticSearch4JApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 托管账号联系人/群聊 会话数据保存
 *
 * @author tigger
 * 2023/11/29 14:52
 **/
@Slf4j
@Component
public class WechatContactMessageDataSaveExecute implements DataSaveExecute<List<WechatContactMessageWrapper>> {
    private static final String MESSAGE_RECORD_PREFIX = "message";

    private static final String ROOM_MESSAGE_RECORD_PREFIX = "roommessage";
    private final ElasticSearch4JApi search4JApi;

    public WechatContactMessageDataSaveExecute(ElasticSearch4JApi search4JApi) {
        this.search4JApi = search4JApi;
    }

    public static String getMessageRecordMonthLevelIndex() {
        return getMessageRecordMonthLevelIndex(new Date());
    }

    public static String getMessageRecordMonthLevelIndex(Date date) {
        return getMonthLevelSuffix(date, getMessageRecordIndex());
    }

    public static String getMonthLevelSuffix(Date date, String indexName) {
        boolean open = true;
        if (open) {
            return indexName + StrUtil.UNDERLINE + DateUtil.format(date, "yyyy_MM");
        } else {
            return indexName;
        }
    }

    public static String getMessageRecordIndex() {
        return MESSAGE_RECORD_PREFIX + getIndexSuffix();
    }

    public static String getRoomMessageRecordMonthLevelIndex() {
        return getRoomMessageRecordMonthLevelIndex(new Date());
    }

    public static String getRoomMessageRecordMonthLevelIndex(Date date) {
        return getMonthLevelSuffix(date, getRoomMessageRecordIndex());
    }

    public static String getRoomMessageRecordIndex() {
        return ROOM_MESSAGE_RECORD_PREFIX + getIndexSuffix();
    }


    private static String getIndexSuffix() {
        String authKey = "BUG44AQEHG8LTLB20PKHL5S3BMIQRJM";
        if (StrUtil.isBlank(authKey)) {
            log.error("获取es索引失败, authKey 不能为空");
            throw new RuntimeException("请配置授权key");
        }
        return StrUtil.DASHED + authKey.toLowerCase();
    }

    @Override

    public void save(List<WechatContactMessageWrapper> messageWrappers) {
        // 1.初始化一下索引

        for (WechatContactMessageWrapper messageWrapper : messageWrappers) {
            List<ContactHistoryMessage> messages = messageWrapper.getMessages();
            List<ContactRoomHistoryMessage> roomMessages = messageWrapper.getRoomMessages();

            try {
                for (List<ContactHistoryMessage> contactHistoryMessageList : Lists.partition(messages, 5000)) {
                    search4JApi.save(contactHistoryMessageList);
                }
            } catch (Exception e) {
                log.info("[插入单聊消息] 异常: {}", ExceptionUtils.getStackTrace(e));
            }

            try {
                for (List<ContactRoomHistoryMessage> roomHistoryMessageList : Lists.partition(roomMessages, 5000)) {
                    search4JApi.save(roomHistoryMessageList);
                }
            } catch (Exception e) {
                log.info("[插入群消息] 异常: {}", ExceptionUtils.getStackTrace(e));
            }
            log.info("[保存消息] 完成, messagesSize: {}, roomMessagesSize: {}", messages.size(), roomMessages.size());
        }
    }

    @Override
    public Runnable init() {
        return null;
    }

}
