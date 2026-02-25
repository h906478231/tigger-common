package cn.tigger.ddd.demo.domain.shared;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 领域事件基类
 * <p>所有领域事件的抽象父类，不可变，记录事件发生的上下文信息</p>
 */
@Getter
public abstract class DomainEvent {

    /** 事件唯一标识 */
    private final String eventId;

    /** 事件发生时间 */
    private final LocalDateTime occurredOn;

    /** 发出事件的聚合类型 */
    private final String aggregateType;

    /** 发出事件的聚合ID */
    private final String aggregateId;

    protected DomainEvent(String aggregateType, String aggregateId) {
        this.eventId = UUID.randomUUID().toString();
        this.occurredOn = LocalDateTime.now();
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
    }
}
