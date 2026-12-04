package com.acme.motus.fleetmanagement.infrastructure.repositories;

import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;
import com.acme.motus.fleetmanagement.infrastructure.entities.VehiclePersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehiclePersistenceRepository extends JpaRepository<VehiclePersistenceEntity, Long> {

    List<VehiclePersistenceEntity> findAllByOrderByIdAsc();

    List<VehiclePersistenceEntity> findByStatusOrderByIdAsc(VehicleStatus status);

    boolean existsByPlate(String plate);

    boolean existsByPlateAndIdNot(String plate, Long id);
}
