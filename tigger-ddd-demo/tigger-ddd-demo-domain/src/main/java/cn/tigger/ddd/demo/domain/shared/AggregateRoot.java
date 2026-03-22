package cn.tigger.ddd.demo.domain.shared;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public abstract class AggregateRoot<ID extends Identifier<?>> {

    private ID id;
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    public ID getId() {
        return id;
    }

    protected void setId(ID id) {
        this.id = id;
    }

    protected void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> events = new ArrayList<>(domainEvents);
        domainEvents.clear();
        return events;
    }

    public void clearEvents() {
        domainEvents.clear();
    }
}
