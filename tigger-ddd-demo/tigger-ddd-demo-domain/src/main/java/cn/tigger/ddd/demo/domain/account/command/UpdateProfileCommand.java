package cn.tigger.ddd.demo.domain.account.command;

import cn.tigger.ddd.demo.domain.account.model.AvatarUrl;
import cn.tigger.ddd.demo.domain.account.model.Nickname;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class UpdateProfileCommand {

    private final UserId userId;
    private final Nickname nickname;
    private final AvatarUrl avatarUrl;
}
