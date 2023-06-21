package cn.tigger.im.dao;

import cn.tigger.im.domain.model.ContactSessionIdQueryModel;
import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import cn.tigger.im.entity.Session;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * (ImSession)表数据库访问层
 *
 * @author tigger
 * @since 2023-06-08 16:09:38
 */
public interface SessionDao extends BaseMapper<Session> {


    List<ContactSessionMessageVO> selectLastContactSessionList(@Param("userId") Long userId);

    /**
     * 查询联系人sessionId
     *
     * @param contactSessionIdQueryModel model
     * @return 会话id
     */
    Long selectSessionId(ContactSessionIdQueryModel contactSessionIdQueryModel);


    List<Long> selectSessionIds(ContactSessionIdQueryModel contactSessionIdQueryModel);


    ContactSessionMessageVO selectSession(@Param("userId") Long userId, @Param("sessionId") Long sessionId);

    void updateLastMsgIdByRoomId(@Param("roomId") Long roomId, @Param("msgId") Long msgId);

    List<Session> selectSessionIdsByFriend(@Param("userId") Long userId, @Param("contactId") Long contactId, @Param("sessionType") Integer sessionType);
}

