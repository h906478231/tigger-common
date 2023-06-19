package cn.tigger.im.dao;

import cn.tigger.im.domain.vo.ContactVO;
import cn.tigger.im.domain.vo.RoomMemberVO;
import cn.tigger.im.entity.ChatRoom;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 聊天群(Group)表数据库访问层
 *
 * @author tigger
 * @since 2023-04-27 14:47:47
 */
public interface RoomDao extends BaseMapper<ChatRoom> {


    List<ContactVO> selectSessionRoomsByUserId(@Param("userId") Long userId);

    List<RoomMemberVO> selectRoomMembersByRoomIdExcluedSelf(@Param("userId") Long userId, @Param("roomId") Long roomId);
}

