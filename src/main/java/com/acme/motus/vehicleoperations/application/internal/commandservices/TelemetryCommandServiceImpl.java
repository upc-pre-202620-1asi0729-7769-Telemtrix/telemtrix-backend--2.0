package com.acme.motus.vehicleoperations.application.internal.commandservices;

import com.acme.motus.fleetmanagement.application.acl.FleetContextFacade;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;
import com.acme.motus.vehicleoperations.application.commandservices.TelemetryCommandService;
import com.acme.motus.vehicleoperations.domain.model.aggregates.Telemetry;
import com.acme.motus.vehicleoperations.domain.model.commands.RecordTelemetryCommand;
import com.acme.motus.vehicleoperations.domain.repositories.TelemetryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TelemetryCommandServiceImpl implements TelemetryCommandService {

    private static final double MIN_FUEL_LEVEL = 0;
    private static final double MAX_FUEL_LEVEL = 100;
    private static final double MIN_ENGINE_TEMPERATURE = 0;
    private static final double MAX_ENGINE_TEMPERATURE = 200;

    private final TelemetryRepository telemetryRepository;
    private final FleetContextFacade fleetContextFacade;

    @Override
    @Transactional
    public Result<Telemetry, ApplicationError> handle(RecordTelemetryCommand command) {
        if (!fleetContextFacade.existsVehicleById(command.vehicleId())) {
            return Result.failure(ApplicationError.notFound(
                    "error.vehicle.not_found",
                    "Vehicle with id " + command.vehicleId() + " was not found"));
        }

        Map<String, String> errors = new HashMap<>();
        if (command.fuelLevel() < MIN_FUEL_LEVEL || command.fuelLevel() > MAX_FUEL_LEVEL) {
            errors.put("fuelLevel", "Fuel level must be between 0 and 100");
        }
        if (command.engineTemperature() < MIN_ENGINE_TEMPERATURE || command.engineTemperature() > MAX_ENGINE_TEMPERATURE) {
            errors.put("engineTemperature", "Engine temperature must be between 0 and 200");
        }
        if (!errors.isEmpty()) {
            return Result.failure(ApplicationError.validationError(
                    "error.validation.failed", "Telemetry values are out of range", errors));
        }

        try {
            Telemetry telemetry = Telemetry.record(
                    command.vehicleId(),
                    command.timestamp(),
                    command.latitude(),
                    command.longitude(),
                    command.speed(),
                    command.fuelLevel(),
                    command.engineTemperature());
            return Result.success(telemetryRepository.save(telemetry));
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("error.validation.invalid_argument", ex.getMessage()));
        }
    }
}
