package cn.tigger.ddd.demo.infrastructure.outbox;

import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class DomainEventOutboxRelayScheduler {

    private final DomainEventOutboxRelay domainEventOutboxRelay;

    @Scheduled(fixedDelayString = "${ddd.outbox.relay-fixed-delay-ms:1000}")
    public void relayPending() {
        domainEventOutboxRelay.publishPending(100);
    }
}