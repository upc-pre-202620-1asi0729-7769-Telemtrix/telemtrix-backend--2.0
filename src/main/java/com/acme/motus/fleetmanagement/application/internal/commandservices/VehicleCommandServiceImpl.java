package com.acme.motus.fleetmanagement.application.internal.commandservices;

import com.acme.motus.fleetmanagement.application.commandservices.VehicleCommandService;
import com.acme.motus.fleetmanagement.domain.model.aggregates.Vehicle;
import com.acme.motus.fleetmanagement.domain.model.commands.ChangeVehicleStatusCommand;
import com.acme.motus.fleetmanagement.domain.model.commands.CreateVehicleCommand;
import com.acme.motus.fleetmanagement.domain.model.commands.DeleteVehicleCommand;
import com.acme.motus.fleetmanagement.domain.model.commands.UpdateVehicleCommand;
import com.acme.motus.fleetmanagement.domain.model.valueobjects.Plate;
import com.acme.motus.fleetmanagement.domain.repositories.VehicleRepository;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VehicleCommandServiceImpl implements VehicleCommandService {

    private static final String NOT_FOUND_CODE = "error.vehicle.not_found";
    private static final String PLATE_TAKEN_CODE = "error.vehicle.plate_taken";
    private static final String INVALID_ARGUMENT_CODE = "error.validation.invalid_argument";

    private final VehicleRepository vehicleRepository;

    @Override
    @Transactional
    public Result<Vehicle, ApplicationError> handle(CreateVehicleCommand command) {
        try {
            Plate plate = new Plate(command.plate());
            if (vehicleRepository.existsByPlate(plate)) {
                return Result.failure(plateTaken(plate));
            }
            Vehicle vehicle = Vehicle.create(
                    plate,
                    command.brand(),
                    command.model(),
                    command.year(),
                    command.odometer(),
                    command.status());
            return Result.success(vehicleRepository.save(vehicle));
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError(INVALID_ARGUMENT_CODE, ex.getMessage()));
        }
    }

    @Override
    @Transactional
    public Result<Vehicle, ApplicationError> handle(UpdateVehicleCommand command) {
        Optional<Vehicle> found = vehicleRepository.findById(command.vehicleId());
        if (found.isEmpty()) {
            return Result.failure(notFound(command.vehicleId()));
        }
        try {
            Vehicle vehicle = found.get();
            Plate plate = new Plate(command.plate());
            if (vehicleRepository.existsByPlateAndIdNot(plate, command.vehicleId())) {
                return Result.failure(plateTaken(plate));
            }
            vehicle.updateDetails(plate, command.brand(), command.model(), command.year());
            if (command.odometer() != null) {
                vehicle.updateOdometer(command.odometer());
            }
            return Result.success(vehicleRepository.save(vehicle));
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError(INVALID_ARGUMENT_CODE, ex.getMessage()));
        } catch (IllegalStateException ex) {
            return Result.failure(ApplicationError.businessRuleViolation("error.business_rule.violation", ex.getMessage()));
        }
    }

    @Override
    @Transactional
    public Result<Vehicle, ApplicationError> handle(ChangeVehicleStatusCommand command) {
        Optional<Vehicle> found = vehicleRepository.findById(command.vehicleId());
        if (found.isEmpty()) {
            return Result.failure(notFound(command.vehicleId()));
        }
        try {
            Vehicle vehicle = found.get();
            vehicle.changeStatus(command.status());
            return Result.success(vehicleRepository.save(vehicle));
        } catch (IllegalStateException ex) {
            return Result.failure(ApplicationError.businessRuleViolation(
                    "error.vehicle.invalid_status_transition", ex.getMessage()));
        }
    }

    @Override
    @Transactional
    public Result<Long, ApplicationError> handle(DeleteVehicleCommand command) {
        if (!vehicleRepository.existsById(command.vehicleId())) {
            return Result.failure(notFound(command.vehicleId()));
        }
        vehicleRepository.deleteById(command.vehicleId());
        return Result.success(command.vehicleId());
    }

    private static ApplicationError notFound(Long vehicleId) {
        return ApplicationError.notFound(NOT_FOUND_CODE, "Vehicle with id " + vehicleId + " was not found");
    }

    private static ApplicationError plateTaken(Plate plate) {
        return ApplicationError.conflict(PLATE_TAKEN_CODE, "A vehicle with plate " + plate.value() + " already exists");
    }
}
