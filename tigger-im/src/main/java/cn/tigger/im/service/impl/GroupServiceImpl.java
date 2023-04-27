package cn.tigger.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.GroupDao;
import cn.tigger.im.entity.Group;
import cn.tigger.im.service.GroupService;
import org.springframework.stereotype.Service;

/**
 * 聊天群(Group)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:47:49
 */
@Service("groupService")
public class GroupServiceImpl extends ServiceImpl<GroupDao, Group> implements GroupService {

}

