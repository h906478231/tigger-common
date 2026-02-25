package cn.tigger.ddd.demo.domain.user.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 已修改个人信息事件
 */
@Getter
public class ProfileUpdatedEvent extends DomainEvent {

    private final String userId;
    private final String nickname;
    private final String avatar;
    private final LocalDateTime updatedAt;

    public ProfileUpdatedEvent(String userId, String nickname, String avatar,
                          LocalDateTime updatedAt) {
        super("UserAccount", userId);
        this.userId = userId;
        this.nickname = nickname;
        this.avatar = avatar;
        this.updatedAt = updatedAt;
    }
}
