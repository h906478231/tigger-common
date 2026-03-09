package cn.tigger.ddd.demo.domain.account.model;

import cn.tigger.ddd.demo.domain.shared.Identifier;
import com.fasterxml.jackson.annotation.JsonCreator;

public class UserId extends Identifier<String> {

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public UserId(String value) {
        super(value);
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException("UserId must not be blank");
        }
    }
}