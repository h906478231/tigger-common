package cn.tigger.ddd.demo.domain.user.service;

import cn.tigger.ddd.demo.domain.user.model.Username;

/**
 * 用户名唯一性检查器
 */
public interface UsernameUniquenessChecker {

    void checkUnique(Username username);
}
