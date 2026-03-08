package cn.tigger.ddd.demo.infrastructure.outbox;

import cn.tigger.ddd.demo.infrastructure.event.DomainEventEnvelope;

import java.util.List;

public interface DomainEventOutboxStore {

    void store(List<DomainEventEnvelope> envelopes);
}