package cn.tigger.ddd.demo.infrastructure.outbox;

import java.util.Collection;

public interface DomainEventOutboxRelay {

    void publishByEventIds(Collection<String> eventIds);

    void publishPending(int batchSize);
}