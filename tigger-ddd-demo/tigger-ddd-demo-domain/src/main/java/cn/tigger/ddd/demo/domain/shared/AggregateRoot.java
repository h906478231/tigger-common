package cn.tigger.ddd.demo.domain.shared;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 聚合根基类
 * <p>所有聚合根的抽象父类，提供领域事件的注册与管理能力</p>
 *
 * @param <ID> 聚合标识符类型
 */
@Getter
public abstract class AggregateRoot<ID extends Identifier<?>> {

    /** 聚合标识 */
    private ID id;

    /** 待发布的领域事件列表 */
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    protected void setId(ID id) {
        this.id = id;
    }

    /**
     * 注册领域事件
     */
    protected void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    /**
     * 获取待发布的领域事件（不可变副本）
     */
    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    /**
     * 清空已注册的领域事件
     */
    public void clearEvents() {
        domainEvents.clear();
    }
}
