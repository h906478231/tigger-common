package cn.tigger.ddd.demo.domain.account.model;

import cn.tigger.ddd.demo.domain.shared.Identifier;

/**
 * 用户账号聚合标识
 */
public class UserId extends Identifier<String> {

    public UserId(String value) {
        super(value);
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException("UserId must not be blank");
        }
    }
}
