package cn.tigger.ddd.demo.domain.account.service;

import cn.tigger.ddd.demo.domain.account.model.UserId;

public interface SessionStateChecker {

    void checkActive(UserId userId);
}
