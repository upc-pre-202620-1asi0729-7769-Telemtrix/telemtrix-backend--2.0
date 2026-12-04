package com.acme.motus.inspectionmanagement.domain.repositories;

import com.acme.motus.inspectionmanagement.domain.model.aggregates.Inspection;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for inspection persistence. Implemented by a JPA adapter in the infrastructure layer.
 */
public interface InspectionRepository {

    Inspection save(Inspection inspection);

    Optional<Inspection> findById(Long id);

    List<Inspection> findAll();

    List<Inspection> findByVehicleId(Long vehicleId);
}
