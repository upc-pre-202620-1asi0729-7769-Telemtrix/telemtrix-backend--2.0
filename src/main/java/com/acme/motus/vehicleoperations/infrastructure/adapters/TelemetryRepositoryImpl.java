package com.acme.motus.vehicleoperations.infrastructure.adapters;

import com.acme.motus.shared.infrastructure.events.DomainEventPublisher;
import com.acme.motus.vehicleoperations.domain.model.aggregates.Telemetry;
import com.acme.motus.vehicleoperations.domain.repositories.TelemetryRepository;
import com.acme.motus.vehicleoperations.infrastructure.assemblers.TelemetryPersistenceAssembler;
import com.acme.motus.vehicleoperations.infrastructure.entities.TelemetryPersistenceEntity;
import com.acme.motus.vehicleoperations.infrastructure.repositories.TelemetryPersistenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter for the domain {@link TelemetryRepository} port.
 * Readings are immutable: only inserts are supported. After save() it registers the
 * recording event on the persisted aggregate and publishes it.
 */
@Component
@RequiredArgsConstructor
public class TelemetryRepositoryImpl implements TelemetryRepository {

    private final TelemetryPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public Telemetry save(Telemetry telemetry) {
        if (telemetry.getId() != null) {
            throw new IllegalStateException("Telemetry readings are immutable and cannot be updated");
        }
        TelemetryPersistenceEntity saved =
                persistenceRepository.save(TelemetryPersistenceAssembler.toPersistenceFromDomain(telemetry));
        Telemetry savedTelemetry = TelemetryPersistenceAssembler.toDomainFromPersistence(saved);
        savedTelemetry.onCreated();
        domainEventPublisher.publishAll(telemetry);
        domainEventPublisher.publishAll(savedTelemetry);
        return savedTelemetry;
    }

    @Override
    public Optional<Telemetry> findById(Long id) {
        return persistenceRepository.findById(id).map(TelemetryPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<Telemetry> findAll() {
        return persistenceRepository.findAllByOrderByTimestampDescIdDesc().stream()
                .map(TelemetryPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public List<Telemetry> findByVehicleId(Long vehicleId) {
        return persistenceRepository.findByVehicleIdOrderByTimestampDescIdDesc(vehicleId).stream()
                .map(TelemetryPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public List<Telemetry> findByVehicleId(Long vehicleId, int page, int size) {
        return persistenceRepository
                .findByVehicleIdOrderByTimestampDescIdDesc(vehicleId, PageRequest.of(page, size))
                .stream()
                .map(TelemetryPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public long countByVehicleId(Long vehicleId) {
        return persistenceRepository.countByVehicleId(vehicleId);
    }

    @Override
    public Optional<Telemetry> findLatestByVehicleId(Long vehicleId) {
        return persistenceRepository.findFirstByVehicleIdOrderByTimestampDescIdDesc(vehicleId)
                .map(TelemetryPersistenceAssembler::toDomainFromPersistence);
    }
}
