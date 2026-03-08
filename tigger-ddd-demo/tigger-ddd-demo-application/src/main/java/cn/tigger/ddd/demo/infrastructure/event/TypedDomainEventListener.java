package cn.tigger.ddd.demo.infrastructure.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.PayloadApplicationEvent;

public abstract class TypedDomainEventListener<T extends DomainEvent> implements ApplicationListener<PayloadApplicationEvent<?>> {

    private final Class<T> eventType;
    private final DomainEventPayloadDeserializer domainEventPayloadDeserializer;

    protected TypedDomainEventListener(Class<T> eventType,
                                       DomainEventPayloadDeserializer domainEventPayloadDeserializer) {
        this.eventType = eventType;
        this.domainEventPayloadDeserializer = domainEventPayloadDeserializer;
    }

    @Override
    public final void onApplicationEvent(PayloadApplicationEvent<?> applicationEvent) {
        Object payload = applicationEvent.getPayload();
        if (!(payload instanceof DomainEventEnvelope)) {
            return;
        }

        DomainEventEnvelope envelope = (DomainEventEnvelope) payload;
        if (!domainEventPayloadDeserializer.supports(envelope, eventType)) {
            return;
        }
        T event = domainEventPayloadDeserializer.deserialize(envelope, eventType);
        onDomainEvent(envelope, event);
    }

    protected abstract void onDomainEvent(DomainEventEnvelope envelope, T event);
}