package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.AvatarUrl;
import cn.tigger.ddd.demo.domain.account.model.Nickname;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ProfileUpdatedEvent extends DomainEvent {

    private final UserId userId;
    private final Nickname nickname;
    private final AvatarUrl avatarUrl;
    private final LocalDateTime updatedAt;

    public ProfileUpdatedEvent(UserId userId, Nickname nickname, AvatarUrl avatarUrl, LocalDateTime updatedAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
        this.updatedAt = updatedAt;
    }
}