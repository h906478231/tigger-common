package cn.tigger.ddd.demo.infrastructure.event;

import java.util.List;

public interface SpringDomainEventPublisher {

    void publish(List<DomainEventEnvelope> envelopes);
}