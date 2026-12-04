package com.acme.motus.vehicleoperations.application.internal.eventhandlers;

import com.acme.motus.vehicleoperations.domain.model.events.TelemetryRecordedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Reacts to {@link TelemetryRecordedEvent} once the transaction has committed.
 * Logs warnings for low fuel or a hot engine; a hook for alerting later on.
 */
@Slf4j
@Component
public class TelemetryRecordedEventHandler {

    private static final double LOW_FUEL_THRESHOLD = 15;
    private static final double HIGH_TEMPERATURE_THRESHOLD = 110;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(TelemetryRecordedEvent event) {
        log.debug("Telemetry recorded: id={}, vehicleId={}, timestamp={}",
                event.telemetryId(), event.vehicleId(), event.timestamp());
        if (event.fuelLevel() < LOW_FUEL_THRESHOLD) {
            log.warn("Low fuel on vehicle {}: {}%", event.vehicleId(), event.fuelLevel());
        }
        if (event.engineTemperature() > HIGH_TEMPERATURE_THRESHOLD) {
            log.warn("High engine temperature on vehicle {}: {}", event.vehicleId(), event.engineTemperature());
        }
    }
}
