package com.acme.motus.shared.domain.model.aggregates;

import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Base class for every domain aggregate root.
 * <p>
 * It is framework-agnostic: aggregates register domain events with
 * {@link #registerDomainEvent(Object)} and the repository adapter publishes
 * them (through the DomainEventPublisher) once the aggregate has been persisted.
 */
@NullMarked
public abstract class AbstractDomainAggregateRoot {

    private final List<Object> domainEvents = new ArrayList<>();

    /**
     * Registers a domain event to be published after the aggregate is saved.
     */
    protected void registerDomainEvent(Object event) {
        domainEvents.add(Objects.requireNonNull(event, "event must not be null"));
    }

    /**
     * @return an unmodifiable view of the pending domain events.
     */
    public List<Object> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    /**
     * Returns the pending events and clears the internal list.
     */
    public List<Object> pullDomainEvents() {
        List<Object> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }
}
