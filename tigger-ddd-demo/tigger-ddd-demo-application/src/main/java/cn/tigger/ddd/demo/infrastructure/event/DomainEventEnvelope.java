package cn.tigger.ddd.demo.infrastructure.event;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public final class DomainEventEnvelope {

    private final String eventId;
    private final String eventType;
    private final String aggregateType;
    private final String aggregateId;
    private final LocalDateTime occurredOn;
    private final String payloadJson;

    public DomainEventEnvelope(String eventId,
                               String eventType,
                               String aggregateType,
                               String aggregateId,
                               LocalDateTime occurredOn,
                               String payloadJson) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.occurredOn = occurredOn;
        this.payloadJson = payloadJson;
    }
}