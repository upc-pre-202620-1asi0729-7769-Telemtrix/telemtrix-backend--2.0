package com.acme.motus.incidentmanagement.application.internal.commandservices;

import com.acme.motus.fleetmanagement.application.acl.FleetContextFacade;
import com.acme.motus.iam.application.acl.IamContextFacade;
import com.acme.motus.incidentmanagement.application.commandservices.IncidentCommandService;
import com.acme.motus.incidentmanagement.domain.model.aggregates.Incident;
import com.acme.motus.incidentmanagement.domain.model.commands.AssignMaintenanceOrderToIncidentCommand;
import com.acme.motus.incidentmanagement.domain.model.commands.DeleteIncidentCommand;
import com.acme.motus.incidentmanagement.domain.model.commands.ReportIncidentCommand;
import com.acme.motus.incidentmanagement.domain.model.commands.ResolveIncidentCommand;
import com.acme.motus.incidentmanagement.domain.repositories.IncidentRepository;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IncidentCommandServiceImpl implements IncidentCommandService {

    private final IncidentRepository incidentRepository;
    private final FleetContextFacade fleetContextFacade;
    private final IamContextFacade iamContextFacade;

    @Override
    @Transactional
    public Result<Incident, ApplicationError> handle(ReportIncidentCommand command) {
        if (!fleetContextFacade.existsVehicleById(command.vehicleId())) {
            return Result.failure(ApplicationError.notFound(
                    "error.vehicle.not_found",
                    "Vehicle with id " + command.vehicleId() + " was not found"));
        }
        if (!iamContextFacade.existsById(command.driverId())) {
            return Result.failure(ApplicationError.notFound(
                    "error.user.not_found",
                    "User with id " + command.driverId() + " was not found"));
        }
        try {
            Incident incident = Incident.report(
                    command.vehicleId(),
                    command.driverId(),
                    command.description(),
                    command.severity(),
                    command.date());
            return Result.success(incidentRepository.save(incident));
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("error.validation.invalid_argument", ex.getMessage()));
        }
    }

    @Override
    @Transactional
    public Result<Long, ApplicationError> handle(DeleteIncidentCommand command) {
        if (!incidentRepository.existsById(command.incidentId())) {
            return Result.failure(ApplicationError.notFound(
                    "error.incident.not_found",
                    "Incident with id " + command.incidentId() + " was not found"));
        }
        incidentRepository.deleteById(command.incidentId());
        return Result.success(command.incidentId());
    }

    @Override
    @Transactional
    public Result<Incident, ApplicationError> handle(AssignMaintenanceOrderToIncidentCommand command) {
        var found = incidentRepository.findById(command.incidentId());
        if (found.isEmpty()) {
            return Result.failure(incidentNotFound(command.incidentId()));
        }
        Incident incident = found.get();
        try {
            incident.assignMaintenanceOrder(command.maintenanceOrderId());
        } catch (IllegalStateException ex) {
            return Result.failure(ApplicationError.conflict("error.incident.invalid_state", ex.getMessage()));
        }
        return Result.success(incidentRepository.save(incident));
    }

    @Override
    @Transactional
    public Result<Incident, ApplicationError> handle(ResolveIncidentCommand command) {
        var found = incidentRepository.findById(command.incidentId());
        if (found.isEmpty()) {
            return Result.failure(incidentNotFound(command.incidentId()));
        }
        Incident incident = found.get();
        try {
            incident.resolve();
        } catch (IllegalStateException ex) {
            return Result.failure(ApplicationError.conflict("error.incident.invalid_state", ex.getMessage()));
        }
        return Result.success(incidentRepository.save(incident));
    }

    private static ApplicationError incidentNotFound(Long id) {
        return ApplicationError.notFound("error.incident.not_found", "Incident with id " + id + " was not found");
    }
}
