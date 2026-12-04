package com.acme.motus.maintenancemanagement.infrastructure.assemblers;

import com.acme.motus.maintenancemanagement.domain.model.aggregates.MaintenanceOrder;
import com.acme.motus.maintenancemanagement.infrastructure.entities.MaintenanceOrderPersistenceEntity;

/**
 * Maps between the MaintenanceOrder aggregate and its JPA entity.
 */
public final class MaintenanceOrderPersistenceAssembler {

    private MaintenanceOrderPersistenceAssembler() {
    }

    public static MaintenanceOrder toDomainFromPersistence(MaintenanceOrderPersistenceEntity entity) {
        return MaintenanceOrder.reconstitute(
                entity.getId(),
                entity.getVehicleId(),
                entity.getType(),
                entity.getDescription(),
                entity.getScheduledDate(),
                entity.getCost(),
                entity.getStatus());
    }

    public static MaintenanceOrderPersistenceEntity toPersistenceFromDomain(MaintenanceOrder order) {
        MaintenanceOrderPersistenceEntity entity = new MaintenanceOrderPersistenceEntity();
        copyToPersistence(order, entity);
        return entity;
    }

    /**
     * Copies the aggregate state into an existing (managed) entity, keeping its identity and audit fields.
     */
    public static void copyToPersistence(MaintenanceOrder order, MaintenanceOrderPersistenceEntity entity) {
        entity.setVehicleId(order.getVehicleId());
        entity.setType(order.getType());
        entity.setDescription(order.getDescription());
        entity.setScheduledDate(order.getScheduledDate());
        entity.setCost(order.getCost());
        entity.setStatus(order.getStatus());
    }
}
