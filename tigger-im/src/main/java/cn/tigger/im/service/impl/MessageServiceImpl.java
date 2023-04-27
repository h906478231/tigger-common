package cn.tigger.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.MessageDao;
import cn.tigger.im.entity.Message;
import cn.tigger.im.service.MessageService;
import org.springframework.stereotype.Service;

/**
 * 单聊记录(Message)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:47:59
 */
@Service("messageService")
public class MessageServiceImpl extends ServiceImpl<MessageDao, Message> implements MessageService {

}

