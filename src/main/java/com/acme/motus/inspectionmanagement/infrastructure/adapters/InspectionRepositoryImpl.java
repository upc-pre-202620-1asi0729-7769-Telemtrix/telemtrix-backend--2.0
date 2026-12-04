package com.acme.motus.inspectionmanagement.infrastructure.adapters;

import com.acme.motus.inspectionmanagement.domain.model.aggregates.Inspection;
import com.acme.motus.inspectionmanagement.domain.repositories.InspectionRepository;
import com.acme.motus.inspectionmanagement.infrastructure.assemblers.InspectionPersistenceAssembler;
import com.acme.motus.inspectionmanagement.infrastructure.entities.InspectionPersistenceEntity;
import com.acme.motus.inspectionmanagement.infrastructure.repositories.InspectionPersistenceRepository;
import com.acme.motus.shared.infrastructure.events.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * JPA adapter for the domain {@link InspectionRepository} port.
 * After save() it registers the completion event for new inspections and publishes all pending events.
 */
@Component
@RequiredArgsConstructor
public class InspectionRepositoryImpl implements InspectionRepository {

    private final InspectionPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public Inspection save(Inspection inspection) {
        boolean isNew = inspection.getId() == null;
        InspectionPersistenceEntity entity;
        if (isNew) {
            entity = InspectionPersistenceAssembler.toPersistenceFromDomain(inspection);
        } else {
            entity = persistenceRepository.findById(inspection.getId())
                    .orElseThrow(() -> new NoSuchElementException("Inspection not found: " + inspection.getId()));
            InspectionPersistenceAssembler.copyToPersistence(inspection, entity);
        }
        InspectionPersistenceEntity saved = persistenceRepository.save(entity);
        Inspection savedInspection = InspectionPersistenceAssembler.toDomainFromPersistence(saved);
        if (isNew) {
            savedInspection.onCreated();
        }
        domainEventPublisher.publishAll(inspection);
        domainEventPublisher.publishAll(savedInspection);
        return savedInspection;
    }

    @Override
    public Optional<Inspection> findById(Long id) {
        return persistenceRepository.findById(id).map(InspectionPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<Inspection> findAll() {
        return persistenceRepository.findAllByOrderByDateDescIdDesc().stream()
                .map(InspectionPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public List<Inspection> findByVehicleId(Long vehicleId) {
        return persistenceRepository.findByVehicleIdOrderByDateDescIdDesc(vehicleId).stream()
                .map(InspectionPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }
}
