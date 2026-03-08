package cn.tigger.ddd.demo.domain.account.aggregate;

import cn.tigger.ddd.demo.domain.account.event.AccountRegisteredEvent;
import cn.tigger.ddd.demo.domain.account.model.Email;
import cn.tigger.ddd.demo.domain.account.model.EncryptedPassword;
import cn.tigger.ddd.demo.domain.account.model.PasswordEncryptor;
import cn.tigger.ddd.demo.domain.account.model.Phone;
import cn.tigger.ddd.demo.domain.account.model.PlainPassword;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.account.model.Username;
import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class UserAccountDomainEventTest {

    @Test
    public void shouldPullAndClearDomainEventsAfterCreate() {
        UserAccount account = UserAccount.create(
                new UserId("user-1"),
                new Username("alice01"),
                EncryptedPassword.fromRaw(new PlainPassword("password123"), new StubPasswordEncryptor()),
                Email.of("alice@test.com"),
                Phone.empty()
        );

        Assert.assertEquals(1, account.getDomainEvents().size());

        List<DomainEvent> pulled = account.pullDomainEvents();
        Assert.assertEquals(1, pulled.size());
        Assert.assertTrue(pulled.get(0) instanceof AccountRegisteredEvent);
        Assert.assertTrue(account.getDomainEvents().isEmpty());
    }

    private static final class StubPasswordEncryptor implements PasswordEncryptor {

        @Override
        public String encrypt(String raw) {
            return "ENC:" + raw;
        }

        @Override
        public boolean matches(String raw, String encrypted) {
            return ("ENC:" + raw).equals(encrypted);
        }
    }
}