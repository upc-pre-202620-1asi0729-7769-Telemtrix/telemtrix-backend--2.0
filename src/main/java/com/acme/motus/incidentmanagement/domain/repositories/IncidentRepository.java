package com.acme.motus.incidentmanagement.domain.repositories;

import com.acme.motus.incidentmanagement.domain.model.aggregates.Incident;
import com.acme.motus.incidentmanagement.domain.model.valueobjects.Severity;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for incident persistence. Implemented by a JPA adapter in the infrastructure layer.
 * Lists are returned newest first.
 */
public interface IncidentRepository {

    Incident save(Incident incident);

    Optional<Incident> findById(Long id);

    List<Incident> findAll();

    List<Incident> findByVehicleId(Long vehicleId);

    List<Incident> findBySeverity(Severity severity);

    boolean existsById(Long id);

    void deleteById(Long id);
}
