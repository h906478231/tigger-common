package cn.tigger.im.service.impl;

import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.domain.group.CreateGroupAnnouncementDTO;
import cn.tigger.im.domain.vo.ContactVO;
import cn.tigger.im.domain.vo.RoomMemberVO;
import cn.tigger.im.entity.ChatRoom;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.RoomDao;
import cn.tigger.im.service.GroupService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 聊天群(Group)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:47:49
 */
@Service("groupService")
public class GroupServiceImpl extends ServiceImpl<RoomDao, ChatRoom> implements GroupService {

    @Override
    public List<ContactVO> groupList() {
        return this.baseMapper.selectSessionRoomsByUserId(UserUtil.getId());
    }

    @Override
    public List<RoomMemberVO> groupMemberList(String roomId) {
        return this.baseMapper.selectRoomMembersByRoomIdExcluedSelf(UserUtil.getId(), Long.valueOf(roomId));
    }

    @Override
    public void createGroupAnnouncement(CreateGroupAnnouncementDTO groupAnnouncementDTO) {

    }
}

