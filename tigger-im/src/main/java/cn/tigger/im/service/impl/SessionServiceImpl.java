package cn.tigger.im.service.impl;

import cn.tigger.im.common.BooleanFlag;
import cn.tigger.im.common.ErrorEnums;
import cn.tigger.im.core.exception.ResException;
import cn.tigger.im.core.utils.MessageUtil;
import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.dao.SessionDao;
import cn.tigger.im.domain.session.CreateSessionDTO;
import cn.tigger.im.domain.session.UpdateRemarkDTO;
import cn.tigger.im.domain.session.UpdateSessionStatusDTO;
import cn.tigger.im.domain.session.UpdateUnReadDTO;
import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import cn.tigger.im.entity.Friend;
import cn.tigger.im.entity.RoomMember;
import cn.tigger.im.entity.Session;
import cn.tigger.im.enums.SessionType;
import cn.tigger.im.service.SessionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * (ImSession)表服务实现类
 *
 * @author tigger
 * @since 2023-06-08 16:09:39
 */
@AllArgsConstructor
@Service("imSessionService")
public class SessionServiceImpl extends ServiceImpl<SessionDao, Session> implements SessionService {

    private final MessageUtil messageUtil;

    @Override
    public void deleteSession(Long userId, Long contactId) {

        // 删除会话
        Session.builder()
                .sessionType(SessionType.FRIEND.getCode())
                .build().delete(new LambdaQueryWrapper<Session>()
                .eq(Session::getUserId, userId)
                .eq(Session::getContactId, contactId));
//        Session.builder()
//                .sessionType(SessionType.FRIEND.getCode())
//                .build().delete(new LambdaQueryWrapper<Session>()
//                .eq(Session::getUserId, contactId)
//                .eq(Session::getContactId, contactId)
//        );

    }

    @Override
    public List<ContactSessionMessageVO> recentMsgList() {
        // FIXME: 2023/6/16 这里要根据sessionid分组，mysql8 的sql_mod 不支持， 默认属性“sql_mode = only_full_group_by”
        List<ContactSessionMessageVO> contactSessionMessages = this.baseMapper.selectLastContactSessionList(UserUtil.getId());
        // 处理查询未读数
        contactSessionMessages.forEach(contactSessionMessageVO -> {
            // 1.查询未读数
//            Map<> messageOffsets = messageUtil.getAllMessageOffset();
//            contactSessionMessages.setUnReadCount(unReadCount);
        });
        return contactSessionMessages;
    }

    @Override
    public ContactSessionMessageVO createSession(CreateSessionDTO createSessionDTO) {
        SessionType sessionType = SessionType.validCode(createSessionDTO.getSessionType());
        Long sessionId;
        Session session = this.baseMapper.selectSessionByIdIgnoreDeleteFlag(Long.valueOf(createSessionDTO.getSessionId()));

        if (session != null) {
            session.setDeleteFlag(BooleanFlag.FALSE.getCode());
            this.baseMapper.updateSessionDeleteFlag(Long.valueOf(createSessionDTO.getSessionId()), BooleanFlag.FALSE.getCode());
            sessionId = session.getId();
        } else {

            // 创建新session
            session = Session.builder()
                    .userId(UserUtil.getId())
                    .contactId(Long.valueOf(createSessionDTO.getContactId()))
                    .sessionType(sessionType.getCode())
                    .createTime(new Date())
                    .build();
            session.insert();
            sessionId = session.getId();
        }
        // 1.更新session 为正常状态
        // 2.返回
        return this.baseMapper.selectSession(UserUtil.getId(), sessionId);
    }

    @Override
    public void updateSessionStatus(UpdateSessionStatusDTO updateDTO) {
        Session.builder()
                .id(Long.valueOf(updateDTO.getSessionId()))
                .status(updateDTO.getStatus())
                .build()
                .updateById();
    }

    @Override
    public void changeRemark(UpdateRemarkDTO updateDTO) {
        Session session = Session.builder().id(Long.valueOf(updateDTO.getSessionId()))
                .build()
                .selectById();
        switch (SessionType.validCode(session.getSessionType())) {
            case FRIEND:
                Friend.builder()
                        .build()
                        .update(new LambdaUpdateWrapper<Friend>()
                                .set(Friend::getRemark, updateDTO.getRemark())
                                .eq(Friend::getUserId, UserUtil.getId())
                                .eq(Friend::getFriendId, session.getContactId())
                        );
                break;
            case CHAT_ROOM:
                // 更新群备注
                RoomMember.builder()
                        .build()
                        .update(new LambdaUpdateWrapper<RoomMember>()
                                .set(RoomMember::getRemark, updateDTO.getRemark())
                                .eq(RoomMember::getUserId, UserUtil.getId())
                                .eq(RoomMember::getRoomId, session.getContactId())
                        );
                break;
            default:
                throw new ResException(ErrorEnums.SYS_ERROR);
        }
    }

    @Override
    public void clearUnRead(UpdateUnReadDTO updateDTO) {
        // 1.根据会话id查询联系人id
        Session session = Session.builder()
                .id(Long.valueOf(updateDTO.getSessionId()))
                .build()
                .selectById();
        // 2.根据会话类型更新未读数
        messageUtil.activeSession(session.getContactId().toString(), UserUtil.getId().toString(), updateDTO.getSessionType());
    }

    @Override
    public List<Session> listFriendIgnoreDeleteFlag(Long userId, Long contactId) {
        return this.baseMapper.selectIgnoreDeleteFlag(userId, contactId, SessionType.FRIEND.getCode());
    }

    @Override
    public void insertOrUpdateBatch(List<Session> updateSessions) {
        if (CollectionUtils.isEmpty(updateSessions)) {
            return;
        }
        Date date = new Date();
        updateSessions.forEach(it -> {
            it.setUpdateTime(date);
        });
        this.baseMapper.insertOrUpdateBatch(updateSessions);
    }


}

