package com.acme.motus.inspectionmanagement.infrastructure.repositories;

import com.acme.motus.inspectionmanagement.infrastructure.entities.InspectionPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InspectionPersistenceRepository extends JpaRepository<InspectionPersistenceEntity, Long> {

    List<InspectionPersistenceEntity> findAllByOrderByDateDescIdDesc();

    List<InspectionPersistenceEntity> findByVehicleIdOrderByDateDescIdDesc(Long vehicleId);
}
