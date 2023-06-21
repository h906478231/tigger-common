package cn.tigger.im.service;

import cn.tigger.im.domain.group.CreateGroupAnnouncementDTO;
import cn.tigger.im.domain.group.GroupInfoVO;
import cn.tigger.im.domain.vo.ContactVO;
import cn.tigger.im.domain.vo.RoomMemberVO;
import com.baomidou.mybatisplus.extension.service.IService;
import cn.tigger.im.entity.ChatRoom;

import java.util.List;

/**
 * 聊天群(Group)表服务接口
 *
 * @author tigger
 * @since 2023-04-27 14:47:49
 */
public interface GroupService extends IService<ChatRoom> {

    List<ContactVO> groupList();

    List<RoomMemberVO> groupMemberList(String roomId);

    void createGroupAnnouncement(CreateGroupAnnouncementDTO groupAnnouncementDTO);

    GroupInfoVO groupInfo(String roomId);
}

