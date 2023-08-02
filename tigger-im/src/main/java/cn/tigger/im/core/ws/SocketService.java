package cn.tigger.im.core.ws;

import cn.tigger.im.core.utils.MessageUtil;
import cn.tigger.im.core.ws.event.req.ClearUnReadEventData;
import cn.tigger.im.core.ws.event.req.ReadMessageEventData;
import cn.tigger.im.entity.Session;
import cn.tigger.im.service.MessageService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 业务处理
 *
 * @author tigger
 * 2023/6/25 11:25
 **/
@AllArgsConstructor
@Service
public class SocketService {

    private final MessageService messageService;
    private final MessageUtil messageUtil;


    /**
     * 已读消息处理
     *
     * @param data 数据data
     */
    public void readMessage(ReadMessageEventData data) {
        List<String> idList = data.getIdList();
        String contactId = data.getContactId();

        messageService.readMessage(idList, contactId);
    }

    public void clearMessageUnread(ClearUnReadEventData data) {
        // 1. 根据会话id和类型查询联系人id
        Session session = Session.builder().build().selectOne(
                new LambdaQueryWrapper<Session>()
                        .eq(Session::getId, Long.valueOf(data.getSessionId()))
                        .eq(Session::getSessionType, data.getSessionType())
        );
        if (null == session) {
            throw new RuntimeException("会话不存在");
        }
        // 更新

        messageUtil.activeSession(session.getContactId(), session.getUserId(), data.getSessionType());


    }
}
