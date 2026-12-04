package com.acme.motus.fleetmanagement.infrastructure.adapters;

import com.acme.motus.fleetmanagement.domain.model.aggregates.Vehicle;
import com.acme.motus.fleetmanagement.domain.model.valueobjects.Plate;
import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;
import com.acme.motus.fleetmanagement.domain.repositories.VehicleRepository;
import com.acme.motus.fleetmanagement.infrastructure.assemblers.VehiclePersistenceAssembler;
import com.acme.motus.fleetmanagement.infrastructure.entities.VehiclePersistenceEntity;
import com.acme.motus.fleetmanagement.infrastructure.repositories.VehiclePersistenceRepository;
import com.acme.motus.shared.infrastructure.events.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * JPA adapter for the domain {@link VehicleRepository} port.
 * After save() it assigns identity, registers the creation event and publishes all pending events.
 */
@Component
@RequiredArgsConstructor
public class VehicleRepositoryImpl implements VehicleRepository {

    private final VehiclePersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public Vehicle save(Vehicle vehicle) {
        boolean isNew = vehicle.getId() == null;
        VehiclePersistenceEntity entity;
        if (isNew) {
            entity = VehiclePersistenceAssembler.toPersistenceFromDomain(vehicle);
        } else {
            entity = persistenceRepository.findById(vehicle.getId())
                    .orElseThrow(() -> new NoSuchElementException("Vehicle not found: " + vehicle.getId()));
            VehiclePersistenceAssembler.copyToPersistence(vehicle, entity);
        }
        VehiclePersistenceEntity saved = persistenceRepository.save(entity);
        Vehicle savedVehicle = VehiclePersistenceAssembler.toDomainFromPersistence(saved);
        if (isNew) {
            savedVehicle.onCreated();
        }
        domainEventPublisher.publishAll(vehicle);
        domainEventPublisher.publishAll(savedVehicle);
        return savedVehicle;
    }

    @Override
    public Optional<Vehicle> findById(Long id) {
        return persistenceRepository.findById(id).map(VehiclePersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<Vehicle> findAll() {
        return persistenceRepository.findAllByOrderByIdAsc().stream()
                .map(VehiclePersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public List<Vehicle> findByStatus(VehicleStatus status) {
        return persistenceRepository.findByStatusOrderByIdAsc(status).stream()
                .map(VehiclePersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public boolean existsById(Long id) {
        return persistenceRepository.existsById(id);
    }

    @Override
    public boolean existsByPlate(Plate plate) {
        return persistenceRepository.existsByPlate(plate.value());
    }

    @Override
    public boolean existsByPlateAndIdNot(Plate plate, Long id) {
        return persistenceRepository.existsByPlateAndIdNot(plate.value(), id);
    }

    @Override
    public void deleteById(Long id) {
        persistenceRepository.deleteById(id);
    }
}
