package com.acme.motus.inspectionmanagement.application.internal.eventhandlers;

import com.acme.motus.inspectionmanagement.domain.model.events.InspectionCompletedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Reacts to {@link InspectionCompletedEvent} once the transaction has committed.
 * Extension point for opening a maintenance order when an inspection has failures.
 */
@Slf4j
@Component
public class InspectionCompletedEventHandler {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(InspectionCompletedEvent event) {
        if (event.hasFailures()) {
            log.warn("Inspection with failures: id={}, vehicleId={}, inspectorId={}",
                    event.inspectionId(), event.vehicleId(), event.inspectorId());
        } else {
            log.info("Inspection completed: id={}, vehicleId={}, inspectorId={}",
                    event.inspectionId(), event.vehicleId(), event.inspectorId());
        }
    }
}
