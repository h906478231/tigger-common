package cn.tigger.ddd.demo.domain.account.event;

import cn.tigger.ddd.demo.domain.account.model.Email;
import cn.tigger.ddd.demo.domain.account.model.Phone;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.account.model.Username;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AccountRegisteredEvent extends DomainEvent {

    private final UserId userId;
    private final Username username;
    private final Email email;
    private final Phone phone;
    private final LocalDateTime registeredAt;

    @JsonCreator
    public AccountRegisteredEvent(@JsonProperty("userId") UserId userId,
                                  @JsonProperty("username") Username username,
                                  @JsonProperty("email") Email email,
                                  @JsonProperty("phone") Phone phone,
                                  @JsonProperty("registeredAt") LocalDateTime registeredAt) {
        super("UserAccount", userId.getValue());
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.registeredAt = registeredAt;
    }
}