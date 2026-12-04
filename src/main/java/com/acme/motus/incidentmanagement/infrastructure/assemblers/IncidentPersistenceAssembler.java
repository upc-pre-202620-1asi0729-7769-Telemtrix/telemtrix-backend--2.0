package com.acme.motus.incidentmanagement.infrastructure.assemblers;

import com.acme.motus.incidentmanagement.domain.model.aggregates.Incident;
import com.acme.motus.incidentmanagement.infrastructure.entities.IncidentPersistenceEntity;

/**
 * Maps between the Incident aggregate and its JPA entity.
 */
public final class IncidentPersistenceAssembler {

    private IncidentPersistenceAssembler() {
    }

    public static Incident toDomainFromPersistence(IncidentPersistenceEntity entity) {
        return Incident.reconstitute(
                entity.getId(),
                entity.getVehicleId(),
                entity.getDriverId(),
                entity.getDescription(),
                entity.getSeverity(),
                entity.getDate(),
                entity.getStatus(),
                entity.getMaintenanceOrderId());
    }

    public static IncidentPersistenceEntity toPersistenceFromDomain(Incident incident) {
        IncidentPersistenceEntity entity = new IncidentPersistenceEntity();
        entity.setVehicleId(incident.getVehicleId());
        entity.setDriverId(incident.getDriverId());
        entity.setDescription(incident.getDescription());
        entity.setSeverity(incident.getSeverity());
        entity.setDate(incident.getDate());
        entity.setStatus(incident.getStatus());
        entity.setMaintenanceOrderId(incident.getMaintenanceOrderId());
        return entity;
    }

    /** Copies the only mutable state of an incident onto its existing entity. */
    public static void copyToPersistence(Incident incident, IncidentPersistenceEntity entity) {
        entity.setStatus(incident.getStatus());
        entity.setMaintenanceOrderId(incident.getMaintenanceOrderId());
    }
}
