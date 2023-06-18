package cn.tigger.im.service.impl;

import cn.tigger.im.common.BooleanFlag;
import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import cn.tigger.im.enums.SessionType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.SessionDao;
import cn.tigger.im.entity.Session;
import cn.tigger.im.service.SessionService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * (ImSession)表服务实现类
 *
 * @author tigger
 * @since 2023-06-08 16:09:39
 */
@Service("imSessionService")
public class SessionServiceImpl extends ServiceImpl<SessionDao, Session> implements SessionService {

    @Override
    public void deleteSession(Long userId, Long contactId) {

        // 删除会话
        Session.builder()
                .sessionType(SessionType.FRIEND.getCode())
                .build().delete(new LambdaQueryWrapper<Session>()
                .eq(Session::getUserId, userId)
                .eq(Session::getContactId, contactId));
        Session.builder()
                .sessionType(SessionType.FRIEND.getCode())
                .build().delete(new LambdaQueryWrapper<Session>()
                .eq(Session::getUserId, contactId)
                .eq(Session::getContactId, contactId)
        );

    }

    @Override
    public List<ContactSessionMessageVO> recentMsgList() {
        // FIXME: 2023/6/16 这里要根据sessionid分组，mysql8 的sql_mod 不支持， 默认属性“sql_mode = only_full_group_by”
        return this.baseMapper.selectLastContactSessionList(UserUtil.getId());
    }

    @Override
    public ContactSessionMessageVO createSession(String sessionId) {
        // 1.更新session 为正常状态
        Session.builder()
                .build().update
                (
                        new LambdaUpdateWrapper<Session>()
                                .set(Session::getDeleteFlag, BooleanFlag.FALSE.getCode())
                                .eq(Session::getUserId, UserUtil.getId())
                                .eq(Session::getId, sessionId)
                );
        // 2.返回
        return this.baseMapper.selectSession(UserUtil.getId(), Long.valueOf(sessionId));
    }


}

