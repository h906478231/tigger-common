package cn.tigger.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.tigger.im.common.ErrorEnums;
import cn.tigger.im.core.build.MessageBuilder;
import cn.tigger.im.core.exception.ResException;
import cn.tigger.im.core.utils.MessageUtil;
import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.core.ws.SocketClient;
import cn.tigger.im.core.ws.event.res.ReceiverGroupMessageEventData;
import cn.tigger.im.core.ws.event.res.ReceiverMessageEventData;
import cn.tigger.im.dao.MessageDao;
import cn.tigger.im.dao.SessionDao;
import cn.tigger.im.domain.GetMessageDTO;
import cn.tigger.im.domain.SendMessageDTO;
import cn.tigger.im.domain.message.MessageVO;
import cn.tigger.im.domain.message.ScrollMessageVO;
import cn.tigger.im.domain.model.ContactSessionIdQueryModel;
import cn.tigger.im.domain.model.SessionContactModel;
import cn.tigger.im.entity.Friend;
import cn.tigger.im.entity.Message;
import cn.tigger.im.entity.RoomMessage;
import cn.tigger.im.entity.Session;
import cn.tigger.im.enums.MessageStatus;
import cn.tigger.im.enums.SessionType;
import cn.tigger.im.service.FriendService;
import cn.tigger.im.service.MessageService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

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
    private final MessageUtil messageUtil;
    private final FriendService friendService;


    @Override
    public ScrollMessageVO messageList(GetMessageDTO getMessageDTO) {
        SessionType sessionType = SessionType.validCode(getMessageDTO.getSessionType());
        List<MessageVO> messages = new ArrayList<>();
        if (SessionType.FRIEND == sessionType) {
            List<SessionContactModel> sessionModels = sessionDao.selectSessionModel(new ContactSessionIdQueryModel(UserUtil.getId(), Long.valueOf(getMessageDTO.getContactId()), getMessageDTO.getSessionType()));
            Long mySessionId = sessionModels.get(0).getUserId().equals(UserUtil.getId()) ? sessionModels.get(0).getSessionId() : sessionModels.get(1).getSessionId();
            messages = this.baseMapper.selectFriendMessages(sessionModels.stream().map(SessionContactModel::getSessionId).collect(Collectors.toList()),
                    getMessageDTO.getSessionType(), UserUtil.getId(), mySessionId);
            return new ScrollMessageVO(messages, 0);
        }
        if (SessionType.CHAT_ROOM == sessionType) {
            Long roomId = Long.valueOf(getMessageDTO.getContactId());
            messages = this.baseMapper.selectRoomMessages(roomId);
            return new ScrollMessageVO(messages, 0);
        }
        throw new ResException(ErrorEnums.SESSION_ERROR);
    }

    @Override
    public void sendMessage(SendMessageDTO sendMessageDTO) {

        sendMessageDTO.valid();

        // 插入消息
        Long msgId;

        SessionType sessionType = SessionType.validCode(sendMessageDTO.getSessionType());
        // TODO: 2023/6/26 非正常好友关系或已经不在群聊
        switch (sessionType) {
            case FRIEND:
                sendFriendMessage(sendMessageDTO);
                break;
            case CHAT_ROOM:
                RoomMessage roomMessage = new RoomMessage();
                BeanUtil.copyProperties(sendMessageDTO, roomMessage);
                roomMessage.setRoomId(Long.valueOf(sendMessageDTO.getContactId()));
                roomMessage.setSender(UserUtil.getId());
                roomMessage.insert();

                //
                msgId = roomMessage.getId();
                // 更新所有加入群的群成员对群的会话id的最后一条消息id
                sessionDao.updateLastMsgIdByRoomId(roomMessage.getRoomId(), msgId);

                // 未读处理
                messageUtil.receiverRoomMessage(String.valueOf(roomMessage.getRoomId()), UserUtil.getId().toString());

                // 推送socket
                ReceiverGroupMessageEventData receiverGroupMessageEventData = new ReceiverGroupMessageEventData();
                BeanUtil.copyProperties(roomMessage, receiverGroupMessageEventData);
                receiverGroupMessageEventData.setMsgId(msgId.toString());
                receiverGroupMessageEventData.setMsgToken(sendMessageDTO.getMsgToken());
                SocketClient.roomMessagePush(roomMessage.getRoomId(), receiverGroupMessageEventData);
                break;
            default:
                throw new ResException(ErrorEnums.SYS_ERROR);
        }

    }

    private void sendFriendMessage(SendMessageDTO sendMessageDTO) {


        // 查询好友关系
        Friend friend = Friend.builder().build().selectOne(
                new LambdaQueryWrapper<Friend>()
                        .eq(Friend::getFriendId, UserUtil.getId())
                        .eq(Friend::getUserId, Long.valueOf(sendMessageDTO.getContactId()))
        );
        if (Objects.isNull(friend)) {
            throw new ResException(ErrorEnums.ILLEGAL_REQUEST);
        }
        boolean deleteFlag = friend.isDelete();
        boolean blackFlag = friend.isBlack();

        ReceiverMessageEventData receiverMessageEventData = new ReceiverMessageEventData();


        List<Session> sessions = sessionDao.selectSessionIdsByFriend(UserUtil.getId(), Long.valueOf(sendMessageDTO.getContactId()), sendMessageDTO.getSessionType());
        Long senderSessionId = null;
        Long reveiverSessionId = null;

        if (deleteFlag) {
            senderSessionId = sessions.get(0).getId();
        } else {
            senderSessionId = Objects.equals(sessions.get(0).getUserId(), UserUtil.getId()) ? sessions.get(0).getId() : sessions.get(1).getId();
            reveiverSessionId = Objects.equals(sessions.get(0).getUserId(), UserUtil.getId()) ? sessions.get(1).getId() : sessions.get(0).getId();
            // 没有删除session都要具备
            int sessionSize = 2;
            if (CollectionUtils.isEmpty(sessions) || sessions.size() != sessionSize) {
                throw new ResException(ErrorEnums.SESSION_ERROR);
            }
        }

        Message message = new Message();
        if (deleteFlag || blackFlag) {
            message.setStatus(MessageStatus.FAILED.getCode());

        } else {
            message.setStatus(MessageStatus.SUCCESS.getCode());
        }

        BeanUtil.copyProperties(sendMessageDTO, message);
        message.setSessionId(senderSessionId);
        message.setSender(UserUtil.getId());
        message.setCreateTime(new Date());
        this.baseMapper.insert(message);
        //
        Long msgId = message.getId();
        // 修改最近会话的最后一条消息id
        for (Session session : sessions) {
            Session.builder().id(session.getId()).lastMsgId(msgId).build().updateById();
        }


        BeanUtil.copyProperties(message, receiverMessageEventData);
        receiverMessageEventData.setMsgId(msgId.toString());
        receiverMessageEventData.setMsgToken(sendMessageDTO.getMsgToken());
        receiverMessageEventData.setSendTime(message.getCreateTime().getTime() / 1000L);
        SocketClient.friendMessagePush(UserUtil.getId(), Long.valueOf(sendMessageDTO.getContactId()), senderSessionId, reveiverSessionId, receiverMessageEventData);
        // 没有被拉黑或者删除, 则返回
        if (!deleteFlag && !blackFlag) {
            return;
        }


        //
        receiverMessageEventData = new ReceiverMessageEventData();
        senderSessionId = Session.builder().build().selectOne(
                new LambdaQueryWrapper<Session>()
                        .eq(Session::getUserId, UserUtil.getId())
                        .eq(Session::getContactId, Long.valueOf(sendMessageDTO.getContactId()))
                        .eq(Session::getSessionType, sendMessageDTO.getSessionType())
        ).getId();
        // 保存系统消息
        if (deleteFlag) {
            message = MessageBuilder.builder().beDeleteMessage(senderSessionId).build();
        } else {
            message = MessageBuilder.builder().beBlackMessage(senderSessionId).build();
        }
        // 系统消息
        message.setStatus(MessageStatus.SUCCESS.getCode());

        message.insert();
        msgId = message.getId();
        // 更新自己的会话最后一条消息
        // 对方把自己拉黑或者删除,自己的会话不会被删除
        Session.builder().id(senderSessionId).lastMsgId(msgId).build().updateById();

        // 推送系统消息
        BeanUtil.copyProperties(message, receiverMessageEventData);
        receiverMessageEventData.setMsgId(msgId.toString());
        receiverMessageEventData.setMsgToken(sendMessageDTO.getMsgToken());
        receiverMessageEventData.setSendTime(message.getCreateTime().getTime() / 1000L);
        SocketClient.friendMessagePush(UserUtil.getId(), Long.valueOf(sendMessageDTO.getContactId()), senderSessionId, null, receiverMessageEventData);

    }

    @Override
    public void readMessage(List<String> idList, String contactId) {
        boolean update = Message.builder().build().update(
                new LambdaUpdateWrapper<Message>()
                        .set(Message::getReadFlag, true)
                        .in(Message::getId, idList)
        );
    }


}

