package cn.tigger.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.GroupMessageDao;
import cn.tigger.im.entity.GroupMessage;
import cn.tigger.im.service.GroupMessageService;
import org.springframework.stereotype.Service;

/**
 * 群聊记录(GroupMessage)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:47:57
 */
@Service("groupMessageService")
public class GroupMessageServiceImpl extends ServiceImpl<GroupMessageDao, GroupMessage> implements GroupMessageService {

}

