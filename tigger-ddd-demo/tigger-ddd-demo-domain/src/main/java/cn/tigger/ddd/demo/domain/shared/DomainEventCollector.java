package cn.tigger.ddd.demo.domain.shared;

import java.util.Collection;

public interface DomainEventCollector {

    void collect(Collection<? extends DomainEvent> events);
}