package cn.tigger.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.GroupMemberRefDao;
import cn.tigger.im.entity.GroupMemberRef;
import cn.tigger.im.service.GroupMemberRefService;
import org.springframework.stereotype.Service;

/**
 * 聊天群成员(GroupMemberRef)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:47:53
 */
@Service("groupMemberRefService")
public class GroupMemberRefServiceImpl extends ServiceImpl<GroupMemberRefDao, GroupMemberRef> implements GroupMemberRefService {

}

