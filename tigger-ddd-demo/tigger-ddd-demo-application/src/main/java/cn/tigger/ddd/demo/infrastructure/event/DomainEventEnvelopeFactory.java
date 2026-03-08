package cn.tigger.ddd.demo.infrastructure.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class DomainEventEnvelopeFactory {

    private final DomainEventPayloadSerializer domainEventPayloadSerializer;

    public List<DomainEventEnvelope> createAll(Collection<? extends DomainEvent> events) {
        return events.stream().map(this::create).collect(Collectors.toList());
    }

    public DomainEventEnvelope create(DomainEvent event) {
        return new DomainEventEnvelope(
                event.getEventId(),
                event.getClass().getName(),
                event.getAggregateType(),
                event.getAggregateId(),
                event.getOccurredOn(),
                domainEventPayloadSerializer.serialize(event)
        );
    }
}