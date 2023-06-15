package cn.tigger.im.service.impl;

import cn.tigger.im.enums.SessionType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
                .eq(Session::getContactId,contactId));
        Session.builder()
                .sessionType(SessionType.FRIEND.getCode())
                .build().delete(new LambdaQueryWrapper<Session>()
                .eq(Session::getUserId, contactId)
                .eq(Session::getContactId,contactId)
        );

    }


}

