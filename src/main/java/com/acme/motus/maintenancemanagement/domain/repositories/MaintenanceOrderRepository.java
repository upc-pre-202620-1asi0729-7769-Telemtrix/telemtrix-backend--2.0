package com.acme.motus.maintenancemanagement.domain.repositories;

import com.acme.motus.maintenancemanagement.domain.model.aggregates.MaintenanceOrder;
import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceStatus;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for maintenance order persistence. Implemented by a JPA adapter in the infrastructure layer.
 */
public interface MaintenanceOrderRepository {

    MaintenanceOrder save(MaintenanceOrder order);

    Optional<MaintenanceOrder> findById(Long id);

    List<MaintenanceOrder> findAll();

    List<MaintenanceOrder> findByStatus(MaintenanceStatus status);

    List<MaintenanceOrder> findByVehicleId(Long vehicleId);
}
