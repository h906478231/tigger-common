package cn.tigger.ddd.demo.infrastructure.outbox;

import cn.tigger.ddd.demo.infrastructure.event.DomainEventEnvelope;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class JdbcDomainEventOutboxStore implements DomainEventOutboxStore {

    static final String TABLE_NAME = "domain_event_outbox";

    private final JdbcTemplate jdbcTemplate;

    public JdbcDomainEventOutboxStore(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public void store(List<DomainEventEnvelope> envelopes) {
        LocalDateTime now = LocalDateTime.now();
        for (DomainEventEnvelope envelope : envelopes) {
            jdbcTemplate.update(
                    "insert into " + TABLE_NAME + " (event_id, event_type, aggregate_type, aggregate_id, occurred_on, payload_json, status, attempt_count, created_at, updated_at) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    envelope.getEventId(),
                    envelope.getEventType(),
                    envelope.getAggregateType(),
                    envelope.getAggregateId(),
                    Timestamp.valueOf(envelope.getOccurredOn()),
                    envelope.getPayloadJson(),
                    OutboxEventStatus.NEW.name(),
                    0,
                    Timestamp.valueOf(now),
                    Timestamp.valueOf(now)
            );
        }
    }
}