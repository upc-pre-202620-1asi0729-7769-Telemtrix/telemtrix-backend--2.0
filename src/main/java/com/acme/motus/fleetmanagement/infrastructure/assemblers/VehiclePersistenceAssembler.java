package com.acme.motus.fleetmanagement.infrastructure.assemblers;

import com.acme.motus.fleetmanagement.domain.model.aggregates.Vehicle;
import com.acme.motus.fleetmanagement.domain.model.valueobjects.Plate;
import com.acme.motus.fleetmanagement.infrastructure.entities.VehiclePersistenceEntity;

/**
 * Maps between the Vehicle aggregate and its JPA entity.
 */
public final class VehiclePersistenceAssembler {

    private VehiclePersistenceAssembler() {
    }

    public static Vehicle toDomainFromPersistence(VehiclePersistenceEntity entity) {
        return Vehicle.reconstitute(
                entity.getId(),
                new Plate(entity.getPlate()),
                entity.getBrand(),
                entity.getModel(),
                entity.getYear(),
                entity.getOdometer(),
                entity.getStatus());
    }

    public static VehiclePersistenceEntity toPersistenceFromDomain(Vehicle vehicle) {
        VehiclePersistenceEntity entity = new VehiclePersistenceEntity();
        copyToPersistence(vehicle, entity);
        return entity;
    }

    /**
     * Copies the aggregate state into an existing (managed) entity, keeping its identity and audit fields.
     */
    public static void copyToPersistence(Vehicle vehicle, VehiclePersistenceEntity entity) {
        entity.setPlate(vehicle.getPlate().value());
        entity.setBrand(vehicle.getBrand());
        entity.setModel(vehicle.getModel());
        entity.setYear(vehicle.getYear());
        entity.setOdometer(vehicle.getOdometer());
        entity.setStatus(vehicle.getStatus());
    }
}
