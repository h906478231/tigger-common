package cn.tigger.im.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.tigger.im.common.BooleanFlag;
import cn.tigger.im.core.loggger.FriendLog;
import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.dao.FriendDao;
import cn.tigger.im.entity.Friend;
import cn.tigger.im.entity.Session;
import cn.tigger.im.enums.FriendStatus;
import cn.tigger.im.enums.SessionType;
import cn.tigger.im.service.FriendService;
import cn.tigger.im.service.SessionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 好友(UserRef)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:48:03
 */
@AllArgsConstructor
@Service("friendService")
public class FriendServiceImpl extends ServiceImpl<FriendDao, Friend> implements FriendService {

    private final SessionService sessionService;

    @Override
    public void addFriend(Long userId, Long contactId) {
        List<Friend> friends = this.list(
                new LambdaQueryWrapper<Friend>()
                        .and(i -> i.eq(Friend::getUserId, userId)
                                .eq(Friend::getFriendId, contactId)
                                .or(j -> j.eq(Friend::getUserId, contactId)
                                        .eq(Friend::getFriendId, userId))
                        )
        );
        // 不存则创建
        if (CollectionUtils.isEmpty(friends)) {
            friends.add(Friend.builder()
                    .userId(userId)
                    .friendId(contactId)
                    .build());
            friends.add(Friend.builder()
                    .userId(contactId)
                    .friendId(userId)
                    .build());
        } else {
            friends.forEach(friend -> {
                friend.setRemark(StrUtil.EMPTY);
                friend.setStatus(FriendStatus.NORMAL.getCode());
            });
        }

        this.saveOrUpdateBatch(friends);


        // 创建会话
        List<Session> updateSessions = sessionService.list(
                new LambdaQueryWrapper<Session>()
                        .and(i -> i.eq(Session::getUserId, userId)
                                .eq(Session::getContactId, contactId)
                                .or(j -> j.eq(Session::getUserId, contactId)
                                        .eq(Session::getContactId, userId))
                        )
        );

        // 不存在会话则创建
        if (CollectionUtils.isEmpty(updateSessions)) {
            updateSessions.add(Session.builder()
                    .userId(userId)
                    .contactId(contactId)
                    .sessionType(SessionType.FRIEND.getCode())
                    .build());
            updateSessions.add(Session.builder()
                    .userId(contactId)
                    .contactId(userId)
                    .sessionType(SessionType.FRIEND.getCode())
                    .build());
        } else {
            updateSessions.forEach(session -> {
                session.setSessionType(SessionType.FRIEND.getCode());
                session.setDeleteFlag(BooleanFlag.FALSE.getCode());
            });
        }

        sessionService.saveOrUpdateBatch(updateSessions);
    }

    @Override
    public void deleteFriend(Long userId, Long contactId) {

        // 删除好友
        Friend.builder()
                .build()
                .update(
                        new LambdaUpdateWrapper<Friend>()
                                .set(Friend::getStatus, FriendStatus.DELETE.getCode())
                                .eq(Friend::getUserId, userId)
                                .eq(Friend::getFriendId, contactId)
                );
    }

    @Override
    public boolean isNormalFriend(Long contactId) {
        Long userId = UserUtil.getId();
        Friend one = this.getOne(
                new LambdaQueryWrapper<Friend>()
                        .eq(Friend::getUserId, contactId)
                        .eq(Friend::getFriendId, userId)
        );
        if (null == one) {
            return false;
        }
        if (one.getStatus().equals(FriendStatus.NORMAL.getCode())) {
            return true;
        }
        return false;
    }

    @Override
    public void saveOrUpdateFriend(Friend friend) {
        Friend one = this.getOne(
                new LambdaQueryWrapper<Friend>()
                        .eq(Friend::getUserId, friend.getUserId())
                        .eq(Friend::getFriendId, friend.getFriendId())
        );
        if (null == one) {
            FriendLog.info("[添加或更新好友] 添加新的好友记录, friendId: {}", friend.getFriendId());
            one = Friend.builder()
                    .userId(friend.getUserId())
                    .friendId(friend.getFriendId())
                    .build();
        }
        this.saveOrUpdate(one);
    }
}

