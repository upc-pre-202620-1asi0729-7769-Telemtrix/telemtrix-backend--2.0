package com.acme.motus.inspectionmanagement.application.internal.commandservices;

import com.acme.motus.fleetmanagement.application.acl.FleetContextFacade;
import com.acme.motus.iam.application.acl.IamContextFacade;
import com.acme.motus.inspectionmanagement.application.commandservices.InspectionCommandService;
import com.acme.motus.inspectionmanagement.domain.model.aggregates.Inspection;
import com.acme.motus.inspectionmanagement.domain.model.commands.CreateInspectionCommand;
import com.acme.motus.inspectionmanagement.domain.repositories.InspectionRepository;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InspectionCommandServiceImpl implements InspectionCommandService {

    private final InspectionRepository inspectionRepository;
    private final FleetContextFacade fleetContextFacade;
    private final IamContextFacade iamContextFacade;

    @Override
    @Transactional
    public Result<Inspection, ApplicationError> handle(CreateInspectionCommand command) {
        if (!fleetContextFacade.existsVehicleById(command.vehicleId())) {
            return Result.failure(ApplicationError.notFound(
                    "error.vehicle.not_found",
                    "Vehicle with id " + command.vehicleId() + " was not found"));
        }
        if (!iamContextFacade.existsById(command.inspectorId())) {
            return Result.failure(ApplicationError.notFound(
                    "error.user.not_found",
                    "User with id " + command.inspectorId() + " was not found"));
        }
        try {
            Inspection inspection = Inspection.create(
                    command.vehicleId(),
                    command.inspectorId(),
                    command.date(),
                    command.items(),
                    command.observations());
            return Result.success(inspectionRepository.save(inspection));
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("error.validation.invalid_argument", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return Result.failure(ApplicationError.businessRuleViolation("error.business_rule.violation", ex.getMessage()));
        }
    }
}
