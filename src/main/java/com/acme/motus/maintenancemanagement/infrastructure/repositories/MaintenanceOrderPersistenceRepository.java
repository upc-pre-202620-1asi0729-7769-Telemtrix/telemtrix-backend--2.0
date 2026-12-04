package com.acme.motus.maintenancemanagement.infrastructure.repositories;

import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceStatus;
import com.acme.motus.maintenancemanagement.infrastructure.entities.MaintenanceOrderPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceOrderPersistenceRepository extends JpaRepository<MaintenanceOrderPersistenceEntity, Long> {

    List<MaintenanceOrderPersistenceEntity> findAllByOrderByScheduledDateDescIdDesc();

    List<MaintenanceOrderPersistenceEntity> findByStatusOrderByScheduledDateDescIdDesc(MaintenanceStatus status);

    List<MaintenanceOrderPersistenceEntity> findByVehicleIdOrderByScheduledDateDescIdDesc(Long vehicleId);
}
