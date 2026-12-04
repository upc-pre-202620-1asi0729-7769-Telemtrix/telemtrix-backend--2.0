package com.acme.motus.incidentmanagement.application.internal.eventhandlers;

import com.acme.motus.incidentmanagement.domain.model.events.IncidentReportedEvent;
import com.acme.motus.incidentmanagement.domain.model.valueobjects.Severity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Reacts to {@link IncidentReportedEvent} once the transaction has committed.
 * Extension point for notifying fleet managers about high-severity incidents.
 */
@Slf4j
@Component
public class IncidentReportedEventHandler {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(IncidentReportedEvent event) {
        if (event.severity() == Severity.HIGH) {
            log.warn("HIGH severity incident reported: id={}, vehicleId={}, driverId={}",
                    event.incidentId(), event.vehicleId(), event.driverId());
        } else {
            log.info("Incident reported: id={}, vehicleId={}, severity={}",
                    event.incidentId(), event.vehicleId(), event.severity());
        }
    }
}
