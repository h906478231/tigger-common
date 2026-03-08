package cn.tigger.ddd.demo.domain.account.aggregate;

import cn.tigger.ddd.demo.domain.account.model.Email;
import cn.tigger.ddd.demo.domain.account.model.EncryptedPassword;
import cn.tigger.ddd.demo.domain.account.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.account.model.Phone;
import cn.tigger.ddd.demo.domain.account.model.PlainPassword;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.account.model.Username;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@AllArgsConstructor
public class UserAccountFactory {

    private final PasswordEncryptor passwordEncryptor;

    public UserAccount create(Username username, PlainPassword plainPassword, Email email, Phone phone) {
        UserId userId = new UserId(UUID.randomUUID().toString());
        return UserAccount.create(
                userId,
                username,
                EncryptedPassword.fromRaw(plainPassword, passwordEncryptor),
                email,
                phone
        );
    }
}