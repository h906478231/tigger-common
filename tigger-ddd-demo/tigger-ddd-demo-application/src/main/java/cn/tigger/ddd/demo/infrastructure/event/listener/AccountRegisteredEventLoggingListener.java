package cn.tigger.ddd.demo.infrastructure.event.listener;

import cn.tigger.ddd.demo.domain.account.event.AccountRegisteredEvent;
import cn.tigger.ddd.demo.domain.account.model.Email;
import cn.tigger.ddd.demo.domain.account.model.Phone;
import cn.tigger.ddd.demo.infrastructure.event.DomainEventEnvelope;
import cn.tigger.ddd.demo.infrastructure.event.DomainEventPayloadDeserializer;
import cn.tigger.ddd.demo.infrastructure.event.TypedDomainEventListener;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
public class AccountRegisteredEventLoggingListener extends TypedDomainEventListener<AccountRegisteredEvent> {

    static final String LOGGER_NAME = AccountRegisteredEventLoggingListener.class.getName();

    private static final Logger LOGGER = Logger.getLogger(LOGGER_NAME);

    public AccountRegisteredEventLoggingListener(DomainEventPayloadDeserializer domainEventPayloadDeserializer) {
        super(AccountRegisteredEvent.class, domainEventPayloadDeserializer);
    }

    @Override
    protected void onDomainEvent(DomainEventEnvelope envelope, AccountRegisteredEvent event) {
        LOGGER.info(String.format(
                "Account registered. eventId=%s, aggregateId=%s, username=%s, email=%s, phone=%s",
                envelope.getEventId(),
                envelope.getAggregateId(),
                event.getUsername().getValue(),
                formatEmail(event.getEmail()),
                formatPhone(event.getPhone())
        ));
    }

    private String formatEmail(Email email) {
        return email == null || email.isEmpty() ? "-" : email.getValue();
    }

    private String formatPhone(Phone phone) {
        return phone == null || phone.isEmpty() ? "-" : phone.getValue();
    }
}