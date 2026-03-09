package cn.tigger.ddd.demo.infrastructure.event.listener;

import cn.tigger.ddd.demo.domain.account.event.AccountRegisteredEvent;
import cn.tigger.ddd.demo.domain.account.model.Email;
import cn.tigger.ddd.demo.domain.account.model.Phone;
import cn.tigger.ddd.demo.domain.account.model.UserId;
import cn.tigger.ddd.demo.domain.account.model.Username;
import cn.tigger.ddd.demo.infrastructure.event.DomainEventEnvelope;
import cn.tigger.ddd.demo.infrastructure.event.DomainEventEnvelopeFactory;
import cn.tigger.ddd.demo.infrastructure.event.DomainEventPayloadDeserializer;
import cn.tigger.ddd.demo.infrastructure.event.DomainEventPayloadSerializer;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.context.PayloadApplicationEvent;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class AccountRegisteredEventLoggingListenerTest {

    @Test
    public void shouldLogAccountRegisteredEventDetails() {
        DomainEventPayloadSerializer serializer = new DomainEventPayloadSerializer();
        DomainEventEnvelopeFactory envelopeFactory = new DomainEventEnvelopeFactory(serializer);
        AccountRegisteredEventLoggingListener listener = new AccountRegisteredEventLoggingListener(new DomainEventPayloadDeserializer());

        AccountRegisteredEvent event = new AccountRegisteredEvent(
                new UserId("user-100"),
                new Username("alice100"),
                Email.of("alice100@test.com"),
                Phone.of("13800138000"),
                LocalDateTime.of(2026, 3, 9, 10, 0, 0)
        );
        DomainEventEnvelope envelope = envelopeFactory.create(event);

        Logger logger = Logger.getLogger(AccountRegisteredEventLoggingListener.LOGGER_NAME);
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.INFO);
        RecordingHandler handler = new RecordingHandler();
        logger.addHandler(handler);
        try {
            listener.onApplicationEvent(new PayloadApplicationEvent<Object>(this, envelope));
        } finally {
            logger.removeHandler(handler);
        }

        Assert.assertEquals(1, handler.messages.size());
        String message = handler.messages.get(0);
        Assert.assertTrue(message.contains("Account registered."));
        Assert.assertTrue(message.contains("alice100"));
        Assert.assertTrue(message.contains("alice100@test.com"));
        Assert.assertTrue(message.contains("13800138000"));
    }

    private static final class RecordingHandler extends Handler {

        private final List<String> messages = new ArrayList<String>();

        @Override
        public void publish(LogRecord record) {
            messages.add(record.getMessage());
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }
}