package cn.tigger.im.service.impl;

import cn.tigger.im.dao.RoomMemberRefDao;
import cn.tigger.im.entity.RoomMember;
import cn.tigger.im.service.GroupMemberService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 聊天群成员(GroupMemberRef)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:47:53
 */
@Service("groupMemberRefService")
public class GroupMemberServiceImpl extends ServiceImpl<RoomMemberRefDao, RoomMember> implements GroupMemberService {

    @Override
    public List<Long> listOnlineMemberIdByRoomId(Long roomId) {

        return RoomMember.builder().build()
                .selectList(
                        new LambdaQueryWrapper<RoomMember>()
                                .select(RoomMember::getUserId)
                                .eq(RoomMember::getRoomId, roomId)
                ).stream().map(RoomMember::getUserId).collect(Collectors.toList());
    }
}

