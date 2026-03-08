package cn.tigger.ddd.demo.infrastructure.outbox;

import cn.tigger.ddd.demo.infrastructure.event.DomainEventEnvelope;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class OutboxEventRecord {

    private final String eventId;
    private final String eventType;
    private final String aggregateType;
    private final String aggregateId;
    private final LocalDateTime occurredOn;
    private final String payloadJson;
    private final OutboxEventStatus status;
    private final int attemptCount;
    private final String lastError;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final LocalDateTime publishedAt;

    public OutboxEventRecord(String eventId,
                             String eventType,
                             String aggregateType,
                             String aggregateId,
                             LocalDateTime occurredOn,
                             String payloadJson,
                             OutboxEventStatus status,
                             int attemptCount,
                             String lastError,
                             LocalDateTime createdAt,
                             LocalDateTime updatedAt,
                             LocalDateTime publishedAt) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.occurredOn = occurredOn;
        this.payloadJson = payloadJson;
        this.status = status;
        this.attemptCount = attemptCount;
        this.lastError = lastError;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.publishedAt = publishedAt;
    }

    public DomainEventEnvelope toEnvelope() {
        return new DomainEventEnvelope(eventId, eventType, aggregateType, aggregateId, occurredOn, payloadJson);
    }
}