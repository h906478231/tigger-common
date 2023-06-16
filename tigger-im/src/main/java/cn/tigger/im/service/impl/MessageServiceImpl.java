package cn.tigger.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.tigger.im.common.ErrorEnums;
import cn.tigger.im.core.exception.ResException;
import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.core.ws.SocketClient;
import cn.tigger.im.core.ws.SocketEventType;
import cn.tigger.im.core.ws.event.SendMessageEventData;
import cn.tigger.im.dao.MessageDao;
import cn.tigger.im.dao.SessionDao;
import cn.tigger.im.domain.GetMessageDTO;
import cn.tigger.im.domain.SendMessageDTO;
import cn.tigger.im.domain.message.MessageVO;
import cn.tigger.im.domain.model.ContactSessionIdQueryModel;
import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import cn.tigger.im.entity.Message;
import cn.tigger.im.service.MessageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 单聊记录(Message)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:47:59
 */
@AllArgsConstructor
@Service("messageService")
public class MessageServiceImpl extends ServiceImpl<MessageDao, Message> implements MessageService {

    private final SessionDao sessionDao;

    @Override
    public List<ContactSessionMessageVO> recentMsgList() {
        // FIXME: 2023/6/16 这里要根据sessionid分组，mysql8 的sql_mod 不支持， 默认属性“sql_mode = only_full_group_by”
        return sessionDao.selectLastContactSessionList(UserUtil.getId());
    }

    @Override
    public List<MessageVO> messageList(GetMessageDTO getMessageDTO) {
        List<Long> sessionIds = sessionDao.selectSessionIds(new ContactSessionIdQueryModel(UserUtil.getId(), Long.valueOf(getMessageDTO.getContactId()), getMessageDTO.getSessionType()));
        return this.baseMapper.selectMessages(sessionIds);
    }

    @Override
    public void sendMessage(SendMessageDTO sendMessageDTO) {

        // 查询会话id
        Long sessionId = sessionDao.selectSessionId(new ContactSessionIdQueryModel(UserUtil.getId(), Long.valueOf(sendMessageDTO.getContactId())));
        if ((null == sessionId || sendMessageDTO.getSessionId() == null)) {
            throw new ResException(ErrorEnums.SYS_ERROR);
        }

        if (!sessionId.equals(Long.valueOf(sendMessageDTO.getSessionId()))) {
            throw new ResException(ErrorEnums.SESSION_ERROR);
        }

        // 插入消息
        Message message = new Message();
        BeanUtil.copyProperties(sendMessageDTO, message);
        message.setSessionId(sessionId);
        message.setSender(UserUtil.getId());
        this.baseMapper.insert(message);

        // TODO: 2023/6/12 推送ws
        SendMessageEventData sendMessageEventData = new SendMessageEventData();
        BeanUtil.copyProperties(message, sendMessageEventData);
        sendMessageEventData.setMsgId(message.getId().toString());
        sendMessageEventData.setMsgToken(sendMessageDTO.getMsgToken());


        // 推送和socket
        List<String> notifyUserIds = Lists.newArrayList(sendMessageDTO.getContactId(), UserUtil.getId().toString());
        SocketClient.emit(SocketEventType.RECEIVE_FRIEND_MESSAGE.getEventName(), notifyUserIds, sendMessageEventData);
    }


}

