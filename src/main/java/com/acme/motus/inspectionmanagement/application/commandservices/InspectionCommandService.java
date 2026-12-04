package com.acme.motus.inspectionmanagement.application.commandservices;

import com.acme.motus.inspectionmanagement.domain.model.aggregates.Inspection;
import com.acme.motus.inspectionmanagement.domain.model.commands.CreateInspectionCommand;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;

/**
 * Write-side use cases for inspections.
 */
public interface InspectionCommandService {

    /**
     * Registers an inspection. Fails with not found when the vehicle or the inspector does not exist,
     * and with a business rule violation when item names are duplicated.
     */
    Result<Inspection, ApplicationError> handle(CreateInspectionCommand command);
}
