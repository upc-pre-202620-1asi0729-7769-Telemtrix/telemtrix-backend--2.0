package com.acme.motus.fleetmanagement.domain.repositories;

import com.acme.motus.fleetmanagement.domain.model.aggregates.Vehicle;
import com.acme.motus.fleetmanagement.domain.model.valueobjects.Plate;
import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for vehicle persistence. Implemented by a JPA adapter in the infrastructure layer.
 */
public interface VehicleRepository {

    Vehicle save(Vehicle vehicle);

    Optional<Vehicle> findById(Long id);

    List<Vehicle> findAll();

    List<Vehicle> findByStatus(VehicleStatus status);

    boolean existsById(Long id);

    boolean existsByPlate(Plate plate);

    boolean existsByPlateAndIdNot(Plate plate, Long id);

    void deleteById(Long id);
}
