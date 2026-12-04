package com.acme.motus.fleetmanagement.application.internal.eventhandlers;

import com.acme.motus.fleetmanagement.domain.model.events.VehicleCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Reacts to {@link VehicleCreatedEvent} once the creating transaction has committed.
 */
@Slf4j
@Component
public class VehicleCreatedEventHandler {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(VehicleCreatedEvent event) {
        log.info("Vehicle registered: id={}, plate={}, status={}", event.vehicleId(), event.plate(), event.status());
    }
}
