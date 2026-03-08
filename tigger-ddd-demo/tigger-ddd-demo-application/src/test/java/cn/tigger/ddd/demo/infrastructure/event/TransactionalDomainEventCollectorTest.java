package cn.tigger.ddd.demo.infrastructure.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import cn.tigger.ddd.demo.infrastructure.outbox.DomainEventOutboxRelay;
import cn.tigger.ddd.demo.infrastructure.outbox.DomainEventOutboxStore;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class TransactionalDomainEventCollectorTest {

    @After
    public void cleanupTransactionSynchronization() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
        TransactionSynchronizationManager.setActualTransactionActive(false);
    }

    @Test
    public void shouldStoreAndRelayImmediatelyWhenNoTransactionExists() {
        RecordingOutboxStore store = new RecordingOutboxStore();
        RecordingRelay relay = new RecordingRelay();
        TransactionalDomainEventCollector collector = new TransactionalDomainEventCollector(
                new DomainEventEnvelopeFactory(new DomainEventPayloadSerializer()),
                store,
                relay
        );

        collector.collect(Collections.singletonList(new TestDomainEvent("agg-1", "created")));

        Assert.assertEquals(1, store.stored.size());
        Assert.assertEquals(1, relay.publishedEventIds.size());
        Assert.assertEquals(store.stored.get(0).getEventId(), relay.publishedEventIds.get(0));
    }

    @Test
    public void shouldStoreBeforeCommitAndRelayAfterCommitWithinTransaction() {
        RecordingOutboxStore store = new RecordingOutboxStore();
        RecordingRelay relay = new RecordingRelay();
        TransactionalDomainEventCollector collector = new TransactionalDomainEventCollector(
                new DomainEventEnvelopeFactory(new DomainEventPayloadSerializer()),
                store,
                relay
        );

        TransactionSynchronizationManager.initSynchronization();
        TransactionSynchronizationManager.setActualTransactionActive(true);

        collector.collect(Collections.singletonList(new TestDomainEvent("agg-2", "updated")));

        Assert.assertTrue(store.stored.isEmpty());
        Assert.assertTrue(relay.publishedEventIds.isEmpty());
        Assert.assertEquals(1, TransactionSynchronizationManager.getSynchronizations().size());

        TransactionSynchronization synchronization = TransactionSynchronizationManager.getSynchronizations().get(0);
        synchronization.beforeCommit(false);
        Assert.assertEquals(1, store.stored.size());
        Assert.assertTrue(relay.publishedEventIds.isEmpty());

        synchronization.afterCommit();
        Assert.assertEquals(1, relay.publishedEventIds.size());
        Assert.assertEquals(store.stored.get(0).getEventId(), relay.publishedEventIds.get(0));

        synchronization.afterCompletion(TransactionSynchronization.STATUS_COMMITTED);
    }

    private static final class RecordingOutboxStore implements DomainEventOutboxStore {

        private final List<DomainEventEnvelope> stored = new ArrayList<>();

        @Override
        public void store(List<DomainEventEnvelope> envelopes) {
            stored.addAll(envelopes);
        }
    }

    private static final class RecordingRelay implements DomainEventOutboxRelay {

        private final List<String> publishedEventIds = new ArrayList<>();

        @Override
        public void publishByEventIds(Collection<String> eventIds) {
            publishedEventIds.addAll(eventIds);
        }

        @Override
        public void publishPending(int batchSize) {
        }
    }

    private static final class TestDomainEvent extends DomainEvent {

        private final String name;

        @JsonCreator
        private TestDomainEvent(@JsonProperty("aggregateId") String aggregateId,
                                @JsonProperty("name") String name) {
            super("TestAggregate", aggregateId);
            this.name = name;
        }

        private String getName() {
            return name;
        }
    }
}