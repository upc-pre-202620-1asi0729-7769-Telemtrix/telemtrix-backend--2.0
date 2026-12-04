package com.acme.motus.incidentmanagement.application.commandservices;

import com.acme.motus.incidentmanagement.domain.model.aggregates.Incident;
import com.acme.motus.incidentmanagement.domain.model.commands.AssignMaintenanceOrderToIncidentCommand;
import com.acme.motus.incidentmanagement.domain.model.commands.DeleteIncidentCommand;
import com.acme.motus.incidentmanagement.domain.model.commands.ReportIncidentCommand;
import com.acme.motus.incidentmanagement.domain.model.commands.ResolveIncidentCommand;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;

/**
 * Write-side use cases for incidents.
 */
public interface IncidentCommandService {

    /**
     * Reports an incident. Fails with not found when the vehicle or the driver does not exist.
     */
    Result<Incident, ApplicationError> handle(ReportIncidentCommand command);

    /**
     * Deletes an incident and answers with the deleted id.
     */
    Result<Long, ApplicationError> handle(DeleteIncidentCommand command);

    /**
     * The fleet manager links a maintenance order to the incident (OPEN/IN_MAINTENANCE -> IN_MAINTENANCE).
     */
    Result<Incident, ApplicationError> handle(AssignMaintenanceOrderToIncidentCommand command);

    /**
     * The fleet manager marks the incident as solved.
     */
    Result<Incident, ApplicationError> handle(ResolveIncidentCommand command);
}
