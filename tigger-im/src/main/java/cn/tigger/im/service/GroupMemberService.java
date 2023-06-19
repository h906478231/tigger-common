package cn.tigger.im.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cn.tigger.im.entity.RoomMember;

import java.util.List;
import java.util.Map;

/**
 * 聊天群成员(GroupMemberRef)表服务接口
 *
 * @author tigger
 * @since 2023-04-27 14:47:53
 */
public interface GroupMemberService extends IService<RoomMember> {

    List<Long> listOnlineMemberIdByRoomId(Long roomId);
}

