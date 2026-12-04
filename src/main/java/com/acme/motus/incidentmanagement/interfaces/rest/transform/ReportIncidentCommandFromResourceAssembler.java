package com.acme.motus.incidentmanagement.interfaces.rest.transform;

import com.acme.motus.incidentmanagement.domain.model.commands.ReportIncidentCommand;
import com.acme.motus.incidentmanagement.interfaces.rest.resources.CreateIncidentResource;

public final class ReportIncidentCommandFromResourceAssembler {

    private ReportIncidentCommandFromResourceAssembler() {
    }

    /**
     * @param driverId the resolved driver (from the JWT for drivers), never taken blindly from the body
     */
    public static ReportIncidentCommand toCommandFromResource(CreateIncidentResource resource, Long driverId) {
        return new ReportIncidentCommand(
                resource.vehicleId(),
                driverId,
                resource.description(),
                resource.severity(),
                resource.date());
    }
}
