package com.acme.motus.maintenancemanagement.application.internal.eventhandlers;

import com.acme.motus.maintenancemanagement.domain.model.events.MaintenanceOrderScheduledEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Reacts to {@link MaintenanceOrderScheduledEvent} once the transaction has committed.
 */
@Slf4j
@Component
public class MaintenanceOrderScheduledEventHandler {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(MaintenanceOrderScheduledEvent event) {
        log.info("Maintenance order scheduled: id={}, vehicleId={}, type={}, scheduledDate={}",
                event.orderId(), event.vehicleId(), event.type(), event.scheduledDate());
    }
}
