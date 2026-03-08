package cn.tigger.ddd.demo.infrastructure.outbox;

import cn.tigger.ddd.demo.infrastructure.event.DomainEventEnvelope;
import cn.tigger.ddd.demo.infrastructure.event.SpringDomainEventPublisher;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JdbcDomainEventOutboxTest {

    @Test
    public void shouldStoreAndRelayOutboxEvents() {
        DataSource dataSource = new DriverManagerDataSource("jdbc:h2:mem:outbox_store_test;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        createSchema(jdbcTemplate);

        JdbcDomainEventOutboxStore store = new JdbcDomainEventOutboxStore(dataSource);
        RecordingPublisher publisher = new RecordingPublisher();
        JdbcDomainEventOutboxRelay relay = new JdbcDomainEventOutboxRelay(dataSource, publisher);

        DomainEventEnvelope envelope = new DomainEventEnvelope(
                "evt-1",
                "cn.tigger.ddd.demo.TestEvent",
                "TestAggregate",
                "agg-1",
                LocalDateTime.now(),
                "{\"name\":\"created\"}"
        );

        store.store(Collections.singletonList(envelope));

        Assert.assertEquals(1, countByStatus(jdbcTemplate, OutboxEventStatus.NEW.name()));

        relay.publishPending(10);

        Assert.assertEquals(1, publisher.published.size());
        Assert.assertEquals("evt-1", publisher.published.get(0).getEventId());
        Assert.assertEquals(1, countByStatus(jdbcTemplate, OutboxEventStatus.PUBLISHED.name()));
    }

    @Test
    public void shouldMarkFailedWhenPublisherThrowsException() {
        DataSource dataSource = new DriverManagerDataSource("jdbc:h2:mem:outbox_fail_test;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        createSchema(jdbcTemplate);

        JdbcDomainEventOutboxStore store = new JdbcDomainEventOutboxStore(dataSource);
        JdbcDomainEventOutboxRelay relay = new JdbcDomainEventOutboxRelay(dataSource, new FailingPublisher());

        DomainEventEnvelope envelope = new DomainEventEnvelope(
                "evt-2",
                "cn.tigger.ddd.demo.TestEvent",
                "TestAggregate",
                "agg-2",
                LocalDateTime.now(),
                "{\"name\":\"failed\"}"
        );
        store.store(Collections.singletonList(envelope));

        relay.publishPending(10);

        Assert.assertEquals(1, countByStatus(jdbcTemplate, OutboxEventStatus.FAILED.name()));
        Integer attempts = jdbcTemplate.queryForObject(
                "select attempt_count from domain_event_outbox where event_id = ?",
                new Object[]{"evt-2"},
                Integer.class
        );
        Assert.assertEquals(Integer.valueOf(1), attempts);
    }

    private void createSchema(JdbcTemplate jdbcTemplate) {
        jdbcTemplate.execute("create table domain_event_outbox (event_id varchar(64) not null primary key, event_type varchar(255) not null, aggregate_type varchar(128) not null, aggregate_id varchar(128) not null, occurred_on timestamp not null, payload_json clob not null, status varchar(32) not null, attempt_count int not null default 0, last_error varchar(1000) null, created_at timestamp not null, updated_at timestamp not null, published_at timestamp null)");
        jdbcTemplate.execute("create index idx_domain_event_outbox_status_occurred_on on domain_event_outbox (status, occurred_on)");
    }

    private int countByStatus(JdbcTemplate jdbcTemplate, String status) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from domain_event_outbox where status = ?",
                new Object[]{status},
                Integer.class
        );
        return count == null ? 0 : count;
    }

    private static final class RecordingPublisher implements SpringDomainEventPublisher {

        private final List<DomainEventEnvelope> published = new ArrayList<>();

        @Override
        public void publish(List<DomainEventEnvelope> envelopes) {
            published.addAll(envelopes);
        }
    }

    private static final class FailingPublisher implements SpringDomainEventPublisher {

        @Override
        public void publish(List<DomainEventEnvelope> envelopes) {
            throw new IllegalStateException("publish failed");
        }
    }
}