package cn.tigger.im.core.ws;

import cn.tigger.im.core.ws.event.req.ReadMessageEventData;
import cn.tigger.im.service.MessageService;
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
}
