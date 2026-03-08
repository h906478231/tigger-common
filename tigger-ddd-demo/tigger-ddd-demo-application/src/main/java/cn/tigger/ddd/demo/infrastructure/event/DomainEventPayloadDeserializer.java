package cn.tigger.ddd.demo.infrastructure.event;

import cn.tigger.ddd.demo.domain.shared.DomainEvent;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class DomainEventPayloadDeserializer {

    private final ObjectMapper objectMapper;

    public DomainEventPayloadDeserializer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    public DomainEvent deserialize(DomainEventEnvelope envelope) {
        return deserialize(envelope, resolveEventType(envelope));
    }

    public <T extends DomainEvent> T deserialize(DomainEventEnvelope envelope, Class<T> expectedType) {
        if (!supports(envelope, expectedType)) {
            throw new IllegalArgumentException("Envelope event type does not match expected type: " + expectedType.getName());
        }
        try {
            return objectMapper.readValue(envelope.getPayloadJson(), expectedType);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to deserialize domain event payload: " + envelope.getEventType(), ex);
        }
    }

    public boolean supports(DomainEventEnvelope envelope, Class<? extends DomainEvent> expectedType) {
        return expectedType.getName().equals(envelope.getEventType());
    }

    @SuppressWarnings("unchecked")
    public Class<? extends DomainEvent> resolveEventType(DomainEventEnvelope envelope) {
        try {
            Class<?> resolved = Class.forName(envelope.getEventType());
            if (!DomainEvent.class.isAssignableFrom(resolved)) {
                throw new IllegalStateException("Event type is not a DomainEvent: " + envelope.getEventType());
            }
            return (Class<? extends DomainEvent>) resolved;
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("Unknown domain event type: " + envelope.getEventType(), ex);
        }
    }
}