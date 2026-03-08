package cn.tigger.ddd.demo.domain.account.repository;

import cn.tigger.ddd.demo.domain.account.aggregate.UserAccount;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.account.model.Username;

/**
 * 用户账号仓储接口
 */
public interface UserAccountRepository {

    void save(UserAccount userAccount);

    UserAccount findById(UserId userId);

    UserAccount findByUsername(Username username);
}
