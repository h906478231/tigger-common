package cn.tigger.ddd.demo.infrastructure.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.context.PayloadApplicationEvent;

import java.time.LocalDateTime;

public class TypedDomainEventListenerTest {

    @Test
    public void shouldDeserializeAndDispatchMatchingEnvelope() {
        DomainEventPayloadSerializer serializer = new DomainEventPayloadSerializer();
        DomainEventPayloadDeserializer deserializer = new DomainEventPayloadDeserializer();
        DomainEventEnvelopeFactory envelopeFactory = new DomainEventEnvelopeFactory(serializer);
        RecordingListener listener = new RecordingListener(deserializer);

        TestDomainEvent event = new TestDomainEvent("agg-1", "created");
        DomainEventEnvelope envelope = envelopeFactory.create(event);

        listener.onApplicationEvent(new PayloadApplicationEvent<Object>(this, envelope));

        Assert.assertNotNull(listener.captured);
        Assert.assertEquals("created", listener.captured.getName());
        Assert.assertEquals(envelope.getEventId(), listener.lastEnvelope.getEventId());
    }

    @Test
    public void shouldIgnoreNonMatchingEnvelope() {
        DomainEventPayloadSerializer serializer = new DomainEventPayloadSerializer();
        DomainEventEnvelopeFactory envelopeFactory = new DomainEventEnvelopeFactory(serializer);
        RecordingListener listener = new RecordingListener(new DomainEventPayloadDeserializer());

        AnotherTestDomainEvent event = new AnotherTestDomainEvent("agg-2", "ignored", true);
        DomainEventEnvelope envelope = envelopeFactory.create(event);

        listener.onApplicationEvent(new PayloadApplicationEvent<Object>(this, envelope));

        Assert.assertNull(listener.captured);
    }

    private static final class RecordingListener extends TypedDomainEventListener<TestDomainEvent> {

        private TestDomainEvent captured;
        private DomainEventEnvelope lastEnvelope;

        private RecordingListener(DomainEventPayloadDeserializer deserializer) {
            super(TestDomainEvent.class, deserializer);
        }

        @Override
        protected void onDomainEvent(DomainEventEnvelope envelope, TestDomainEvent event) {
            this.lastEnvelope = envelope;
            this.captured = event;
        }
    }

    private static final class TestDomainEvent extends DomainEvent {

        private final String name;
        private final LocalDateTime happenedAt;

        @JsonCreator
        private TestDomainEvent(@JsonProperty("aggregateId") String aggregateId,
                                @JsonProperty("name") String name,
                                @JsonProperty("happenedAt") LocalDateTime happenedAt) {
            super("TestAggregate", aggregateId);
            this.name = name;
            this.happenedAt = happenedAt == null ? LocalDateTime.now() : happenedAt;
        }

        private TestDomainEvent(String aggregateId, String name) {
            this(aggregateId, name, LocalDateTime.now());
        }

        public String getName() {
            return name;
        }

        public LocalDateTime getHappenedAt() {
            return happenedAt;
        }
    }

    private static final class AnotherTestDomainEvent extends DomainEvent {

        private final String name;

        @JsonCreator
        private AnotherTestDomainEvent(@JsonProperty("aggregateId") String aggregateId,
                                       @JsonProperty("name") String name) {
            super("AnotherAggregate", aggregateId);
            this.name = name;
        }

        private AnotherTestDomainEvent(String aggregateId, String name, boolean ignored) {
            super("AnotherAggregate", aggregateId);
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }
}