package cn.tigger.ddd.demo.infrastructure.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import cn.tigger.ddd.demo.domain.shared.DomainEventCollector;
import cn.tigger.ddd.demo.infrastructure.outbox.DomainEventOutboxRelay;
import cn.tigger.ddd.demo.infrastructure.outbox.DomainEventOutboxStore;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class TransactionalDomainEventCollector implements DomainEventCollector {

    private static final Object RESOURCE_KEY = TransactionalDomainEventCollector.class;

    private final DomainEventEnvelopeFactory domainEventEnvelopeFactory;
    private final DomainEventOutboxStore domainEventOutboxStore;
    private final DomainEventOutboxRelay domainEventOutboxRelay;

    @Override
    public void collect(Collection<? extends DomainEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }

        List<DomainEventEnvelope> envelopes = domainEventEnvelopeFactory.createAll(events);
        if (isTransactionalContext()) {
            currentBuffer().addAll(envelopes);
            return;
        }

        domainEventOutboxStore.store(envelopes);
        domainEventOutboxRelay.publishByEventIds(eventIdsOf(envelopes));
    }

    private boolean isTransactionalContext() {
        return TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive();
    }

    private EventBuffer currentBuffer() {
        EventBuffer existing = (EventBuffer) TransactionSynchronizationManager.getResource(RESOURCE_KEY);
        if (existing != null) {
            return existing;
        }

        final EventBuffer created = new EventBuffer();
        TransactionSynchronizationManager.bindResource(RESOURCE_KEY, created);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void beforeCommit(boolean readOnly) {
                if (readOnly || created.isEmpty()) {
                    return;
                }
                domainEventOutboxStore.store(created.snapshot());
            }

            @Override
            public void afterCommit() {
                if (created.isEmpty()) {
                    return;
                }
                domainEventOutboxRelay.publishByEventIds(created.eventIds());
            }

            @Override
            public void afterCompletion(int status) {
                TransactionSynchronizationManager.unbindResourceIfPossible(RESOURCE_KEY);
                created.clear();
            }
        });
        return created;
    }

    private List<String> eventIdsOf(List<DomainEventEnvelope> envelopes) {
        return envelopes.stream().map(DomainEventEnvelope::getEventId).collect(Collectors.toList());
    }

    private static final class EventBuffer {

        private final List<DomainEventEnvelope> events = new ArrayList<>();

        private void addAll(List<DomainEventEnvelope> envelopes) {
            events.addAll(envelopes);
        }

        private boolean isEmpty() {
            return events.isEmpty();
        }

        private List<DomainEventEnvelope> snapshot() {
            return new ArrayList<>(events);
        }

        private List<String> eventIds() {
            List<String> ids = new ArrayList<>(events.size());
            for (DomainEventEnvelope event : events) {
                ids.add(event.getEventId());
            }
            return ids;
        }

        private void clear() {
            events.clear();
        }
    }
}