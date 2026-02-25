package cn.tigger.ddd.demo.domain.user.repository;

import cn.tigger.ddd.demo.domain.user.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.user.model.UserId;
import cn.tigger.ddd.demo.domain.user.model.Username;

/**
 * 用户账号仓储接口
 */
public interface UserAccountRepository {

    void save(UserAccount userAccount);

    UserAccount findById(UserId userId);

    UserAccount findByUsername(Username username);
}
