package cn.tigger.im.dao;

import cn.tigger.im.domain.model.ContactSessionIdQueryModel;
import cn.tigger.im.domain.model.SessionContactModel;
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
    /**
     * 批量新增数据（MyBatis原生foreach方法）
     *
     * @param entities List<ImSession> 实例对象列表
     * @return 影响行数
     */
    int insertBatch(@Param("entities") List<Session> entities);

    /**
     * 批量新增或按主键更新数据（MyBatis原生foreach方法）
     *
     * @param entities List<ImSession> 实例对象列表
     * @return 影响行数
     * @throws org.springframework.jdbc.BadSqlGrammarException 入参是空List的时候会抛SQL语句错误的异常，请自行校验入参
     */
    int insertOrUpdateBatch(@Param("entities") List<Session> entities);

    List<ContactSessionMessageVO> selectLastContactSessionList(@Param("userId") Long userId);

    /**
     * 查询联系人sessionId
     *
     * @param contactSessionIdQueryModel model
     * @return 会话id
     */
    Long selectSessionId(ContactSessionIdQueryModel contactSessionIdQueryModel);


    List<SessionContactModel> selectSessionModel(ContactSessionIdQueryModel contactSessionIdQueryModel);


    ContactSessionMessageVO selectSession(@Param("userId") Long userId, @Param("sessionId") Long sessionId);

    void updateLastMsgIdByRoomId(@Param("roomId") Long roomId, @Param("msgId") Long msgId);

    List<Session> selectSessionIdsByFriend(@Param("userId") Long userId, @Param("contactId") Long contactId, @Param("sessionType") Integer sessionType);

    List<Session> selectIgnoreDeleteFlag(@Param("userId") Long userId, @Param("contactId") Long contactId, @Param("sessionType") Integer sessionType);

    Session selectSessionByIdIgnoreDeleteFlag(@Param("sessionId") Long sessionId);

    void updateSessionDeleteFlag(@Param("sessionId") Long sessionId, @Param("deleteFlag") Integer deleteFlag);
}

