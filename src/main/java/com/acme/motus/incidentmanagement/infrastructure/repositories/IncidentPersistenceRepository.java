package com.acme.motus.incidentmanagement.infrastructure.repositories;

import com.acme.motus.incidentmanagement.domain.model.valueobjects.Severity;
import com.acme.motus.incidentmanagement.infrastructure.entities.IncidentPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentPersistenceRepository extends JpaRepository<IncidentPersistenceEntity, Long> {

    List<IncidentPersistenceEntity> findAllByOrderByDateDescIdDesc();

    List<IncidentPersistenceEntity> findByVehicleIdOrderByDateDescIdDesc(Long vehicleId);

    List<IncidentPersistenceEntity> findBySeverityOrderByDateDescIdDesc(Severity severity);
}
