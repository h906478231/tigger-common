package cn.tigger.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.dao.MessageDao;
import cn.tigger.im.dao.SessionDao;
import cn.tigger.im.domain.GetMessageDTO;
import cn.tigger.im.domain.SendMessageDTO;
import cn.tigger.im.domain.model.ContactSessionIdQueryModel;
import cn.tigger.im.domain.model.MessageModel;
import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import cn.tigger.im.entity.Message;
import cn.tigger.im.service.MessageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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

        return sessionDao.selectLastContactSessionList(UserUtil.getId());
    }

    @Override
    public List<MessageModel> messageList(GetMessageDTO getMessageDTO) {
        List<Long> sessionIds = sessionDao.selectSessionIds(new ContactSessionIdQueryModel(UserUtil.getId(), Long.valueOf(getMessageDTO.getContactId()), getMessageDTO.getSessionType()));
        return this.baseMapper.selectMessages(sessionIds);
    }

    @Override
    public void sendMessage(SendMessageDTO sendMessageDTO) {

        // 查询会话id
        Long sessionId = sessionDao.selectSessionId(new ContactSessionIdQueryModel(UserUtil.getId(), Long.valueOf(sendMessageDTO.getContactId()), sendMessageDTO.getSessionType()));

        // 插入消息
        Message message = new Message();
        BeanUtil.copyProperties(sendMessageDTO, message);
        message.setSessionId(sessionId);
        message.setSender(UserUtil.getId());
        this.baseMapper.insert(message);
        // TODO: 2023/6/12 推送ws
    }
}

