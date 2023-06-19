package cn.tigger.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.tigger.im.common.ErrorEnums;
import cn.tigger.im.core.exception.ResException;
import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.core.ws.SocketClient;
import cn.tigger.im.core.ws.event.ReceiverGroupMessageEventData;
import cn.tigger.im.core.ws.event.ReceiverMessageEventData;
import cn.tigger.im.dao.MessageDao;
import cn.tigger.im.dao.SessionDao;
import cn.tigger.im.domain.GetMessageDTO;
import cn.tigger.im.domain.SendMessageDTO;
import cn.tigger.im.domain.message.MessageVO;
import cn.tigger.im.domain.model.ContactSessionIdQueryModel;
import cn.tigger.im.entity.Message;
import cn.tigger.im.entity.RoomMessage;
import cn.tigger.im.entity.Session;
import cn.tigger.im.enums.SessionType;
import cn.tigger.im.service.MessageService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.BiConsumer;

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
    public List<MessageVO> messageList(GetMessageDTO getMessageDTO) {
        List<Long> sessionIds = sessionDao.selectSessionIds(new ContactSessionIdQueryModel(UserUtil.getId(), Long.valueOf(getMessageDTO.getContactId()), getMessageDTO.getSessionType()));
        return this.baseMapper.selectMessages(sessionIds);
    }

    @Override
    public void sendMessage(SendMessageDTO sendMessageDTO) {

        // 查询会话id
        Session session = Session.builder().build().selectById(sendMessageDTO.getSessionId());

        if (null == session) {
            throw new ResException(ErrorEnums.SESSION_ERROR);
        }

        // 更新会话的最近msgId
        BiConsumer<Long, Long> updateLastMsgInvoker = (it1, it2) -> {
            Session.builder().id(it1).lastMsgId(it2).build().updateById();
        };


        // 插入消息
        Long msgId;
        Long sessionId = session.getId();
        SessionType sessionType = SessionType.validCode(session.getSessionType());
        switch (sessionType) {
            case FRIEND:
                Message message = new Message();
                BeanUtil.copyProperties(sendMessageDTO, message);
                message.setSessionId(sessionId);
                message.setSender(UserUtil.getId());
                this.baseMapper.insert(message);
                msgId = message.getId();
                ReceiverMessageEventData receiverMessageEventData = new ReceiverMessageEventData();
                BeanUtil.copyProperties(message, receiverMessageEventData);
                receiverMessageEventData.setMsgId(msgId.toString());
                updateLastMsgInvoker.accept(sessionId, msgId);
                SocketClient.friendMessagePush(UserUtil.getId(), Long.valueOf(sendMessageDTO.getContactId()), receiverMessageEventData);
                break;
            case CHAT_ROOM:
                RoomMessage roomMessage = new RoomMessage();
                BeanUtil.copyProperties(sendMessageDTO, roomMessage);
                roomMessage.setSessionId(sessionId);
                roomMessage.setRoomId(Long.valueOf(sendMessageDTO.getContactId()));
                roomMessage.setSender(UserUtil.getId());
                roomMessage.insert();
                msgId = roomMessage.getId();
                ReceiverGroupMessageEventData receiverGroupMessageEventData = new ReceiverGroupMessageEventData();
                BeanUtil.copyProperties(roomMessage, receiverGroupMessageEventData);
                receiverGroupMessageEventData.setMsgId(msgId.toString());
                updateLastMsgInvoker.accept(sessionId, msgId);
                SocketClient.roomMessagePush(roomMessage.getRoomId(), receiverGroupMessageEventData);
                break;
            default:
                throw new ResException(ErrorEnums.SYS_ERROR);
        }
    }


}

