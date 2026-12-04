package com.acme.motus.vehicleoperations.application.commandservices;

import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;
import com.acme.motus.vehicleoperations.domain.model.aggregates.Telemetry;
import com.acme.motus.vehicleoperations.domain.model.commands.RecordTelemetryCommand;

/**
 * Write-side use cases for telemetry.
 */
public interface TelemetryCommandService {

    /**
     * Records a reading. Fails with not found when the vehicle does not exist,
     * or with a validation error when fuel level or engine temperature are out of range.
     */
    Result<Telemetry, ApplicationError> handle(RecordTelemetryCommand command);
}
