package cn.tigger.ddd.demo.infrastructure.outbox;

import cn.tigger.ddd.demo.infrastructure.event.DomainEventEnvelope;
import cn.tigger.ddd.demo.infrastructure.event.SpringDomainEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JdbcDomainEventOutboxRelay implements DomainEventOutboxRelay {

    private final JdbcTemplate jdbcTemplate;
    private final SpringDomainEventPublisher springDomainEventPublisher;

    public JdbcDomainEventOutboxRelay(DataSource dataSource,
                                      SpringDomainEventPublisher springDomainEventPublisher) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
        this.springDomainEventPublisher = springDomainEventPublisher;
    }

    @Override
    public void publishByEventIds(Collection<String> eventIds) {
        if (eventIds == null || eventIds.isEmpty()) {
            return;
        }
        List<OutboxEventRecord> records = findByEventIds(eventIds);
        publishRecords(records);
    }

    @Override
    public void publishPending(int batchSize) {
        if (batchSize <= 0) {
            return;
        }
        List<OutboxEventRecord> records = jdbcTemplate.query(
                "select event_id, event_type, aggregate_type, aggregate_id, occurred_on, payload_json, status, attempt_count, last_error, created_at, updated_at, published_at from " + JdbcDomainEventOutboxStore.TABLE_NAME + " where status in (?, ?) order by occurred_on asc, created_at asc limit ?",
                new Object[]{OutboxEventStatus.NEW.name(), OutboxEventStatus.FAILED.name(), batchSize},
                (rs, rowNum) -> mapRecord(rs)
        );
        publishRecords(records);
    }

    private List<OutboxEventRecord> findByEventIds(Collection<String> eventIds) {
        List<String> values = new ArrayList<>(eventIds);
        if (values.isEmpty()) {
            return Collections.emptyList();
        }
        String placeholders = values.stream().map(it -> "?").collect(Collectors.joining(", "));
        String sql = "select event_id, event_type, aggregate_type, aggregate_id, occurred_on, payload_json, status, attempt_count, last_error, created_at, updated_at, published_at from " + JdbcDomainEventOutboxStore.TABLE_NAME + " where event_id in (" + placeholders + ") and status in (?, ?) order by occurred_on asc, created_at asc";
        List<Object> args = new ArrayList<Object>(values);
        args.add(OutboxEventStatus.NEW.name());
        args.add(OutboxEventStatus.FAILED.name());
        return jdbcTemplate.query(sql, args.toArray(), (rs, rowNum) -> mapRecord(rs));
    }

    private void publishRecords(List<OutboxEventRecord> records) {
        for (OutboxEventRecord record : records) {
            try {
                springDomainEventPublisher.publish(Collections.singletonList(record.toEnvelope()));
                markPublished(record.getEventId());
            } catch (RuntimeException ex) {
                markFailed(record.getEventId(), record.getAttemptCount() + 1, ex);
            }
        }
    }

    private void markPublished(String eventId) {
        LocalDateTime now = LocalDateTime.now();
        jdbcTemplate.update(
                "update " + JdbcDomainEventOutboxStore.TABLE_NAME + " set status = ?, published_at = ?, updated_at = ?, last_error = null where event_id = ?",
                OutboxEventStatus.PUBLISHED.name(),
                Timestamp.valueOf(now),
                Timestamp.valueOf(now),
                eventId
        );
    }

    private void markFailed(String eventId, int attemptCount, RuntimeException ex) {
        LocalDateTime now = LocalDateTime.now();
        String message = ex.getMessage();
        if (message != null && message.length() > 1000) {
            message = message.substring(0, 1000);
        }
        jdbcTemplate.update(
                "update " + JdbcDomainEventOutboxStore.TABLE_NAME + " set status = ?, attempt_count = ?, last_error = ?, updated_at = ? where event_id = ?",
                OutboxEventStatus.FAILED.name(),
                attemptCount,
                message,
                Timestamp.valueOf(now),
                eventId
        );
    }

    private OutboxEventRecord mapRecord(ResultSet rs) throws SQLException {
        return new OutboxEventRecord(
                rs.getString("event_id"),
                rs.getString("event_type"),
                rs.getString("aggregate_type"),
                rs.getString("aggregate_id"),
                toLocalDateTime(rs.getTimestamp("occurred_on")),
                rs.getString("payload_json"),
                OutboxEventStatus.valueOf(rs.getString("status")),
                rs.getInt("attempt_count"),
                rs.getString("last_error"),
                toLocalDateTime(rs.getTimestamp("created_at")),
                toLocalDateTime(rs.getTimestamp("updated_at")),
                toLocalDateTime(rs.getTimestamp("published_at"))
        );
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}