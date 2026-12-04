package com.acme.motus.vehicleoperations.infrastructure.repositories;

import com.acme.motus.vehicleoperations.infrastructure.entities.TelemetryPersistenceEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TelemetryPersistenceRepository extends JpaRepository<TelemetryPersistenceEntity, Long> {

    List<TelemetryPersistenceEntity> findAllByOrderByTimestampDescIdDesc();

    List<TelemetryPersistenceEntity> findByVehicleIdOrderByTimestampDescIdDesc(Long vehicleId);

    List<TelemetryPersistenceEntity> findByVehicleIdOrderByTimestampDescIdDesc(Long vehicleId, Pageable pageable);

    Optional<TelemetryPersistenceEntity> findFirstByVehicleIdOrderByTimestampDescIdDesc(Long vehicleId);

    long countByVehicleId(Long vehicleId);
}
