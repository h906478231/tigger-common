package cn.tigger.ddd.demo.infrastructure.event;

import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class SpringApplicationDomainEventPublisher implements SpringDomainEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(List<DomainEventEnvelope> envelopes) {
        for (DomainEventEnvelope envelope : envelopes) {
            applicationEventPublisher.publishEvent(envelope);
        }
    }
}