package com.acme.motus.incidentmanagement.interfaces.rest.transform;

import com.acme.motus.incidentmanagement.domain.model.aggregates.Incident;
import com.acme.motus.incidentmanagement.interfaces.rest.resources.IncidentResource;

public final class IncidentResourceFromEntityAssembler {

    private IncidentResourceFromEntityAssembler() {
    }

    public static IncidentResource toResourceFromEntity(Incident incident) {
        return new IncidentResource(
                incident.getId(),
                incident.getVehicleId(),
                incident.getDriverId(),
                incident.getDescription(),
                incident.getSeverity().name(),
                incident.getDate(),
                incident.getStatus().name(),
                incident.getMaintenanceOrderId());
    }
}
