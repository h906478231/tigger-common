package cn.tigger.im.service.impl;

import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.dao.AnnouncementDao;
import cn.tigger.im.dao.RoomDao;
import cn.tigger.im.domain.group.CreateGroupAnnouncementDTO;
import cn.tigger.im.domain.group.GroupInfoVO;
import cn.tigger.im.domain.vo.ContactVO;
import cn.tigger.im.domain.vo.RoomMemberVO;
import cn.tigger.im.entity.ChatRoom;
import cn.tigger.im.service.GroupService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 聊天群(Group)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:47:49
 */
@AllArgsConstructor
@Service("groupService")
public class GroupServiceImpl extends ServiceImpl<RoomDao, ChatRoom> implements GroupService {
    private final AnnouncementDao announcementDao;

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

    @Override
    public GroupInfoVO groupInfo(String roomId) {
        // TODO: 2023/6/21
        // 1.查询群信息
        // 2.查询群成员
        // 3.查询群公告
        return announcementDao.selectRoomInfo(roomId);
    }
}

