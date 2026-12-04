package com.acme.motus.shared.infrastructure.events;

import com.acme.motus.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Publishes domain events registered on aggregates.
 * Repository adapters call {@link #publishAll(AbstractDomainAggregateRoot)} right after save().
 */
@Component
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public void publish(Object event) {
        applicationEventPublisher.publishEvent(event);
    }

    /**
     * Publishes and clears every pending event of the aggregate.
     */
    public void publishAll(AbstractDomainAggregateRoot aggregate) {
        aggregate.pullDomainEvents().forEach(this::publish);
    }
}
