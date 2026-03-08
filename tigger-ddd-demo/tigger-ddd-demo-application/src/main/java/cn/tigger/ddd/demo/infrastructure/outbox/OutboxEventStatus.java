package cn.tigger.ddd.demo.infrastructure.outbox;

public enum OutboxEventStatus {

    NEW,

    FAILED,

    PUBLISHED
}