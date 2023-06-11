package cn.tigger.im.service.impl;

import cn.hutool.core.lang.UUID;
import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.dao.SessionDao;
import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.MessageDao;
import cn.tigger.im.entity.Message;
import cn.tigger.im.service.MessageService;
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
}

