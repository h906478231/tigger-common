package cn.tigger.ddd.demo.domain.account.service;

import cn.tigger.ddd.demo.domain.account.model.UserId;

public interface AdminPermissionChecker {

    void check(UserId operatorId);
}
