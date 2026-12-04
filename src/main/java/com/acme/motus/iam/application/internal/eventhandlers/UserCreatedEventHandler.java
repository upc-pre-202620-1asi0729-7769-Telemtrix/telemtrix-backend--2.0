package com.acme.motus.iam.application.internal.eventhandlers;

import com.acme.motus.iam.domain.model.events.UserCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Reacts to {@link UserCreatedEvent} once the creating transaction has committed.
 * Extension point for welcome emails, audit trails, etc.
 */
@Slf4j
@Component
public class UserCreatedEventHandler {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(UserCreatedEvent event) {
        log.info("User created: id={}, email={}, role={}", event.userId(), event.email(), event.role());
    }
}
