package com.acme.motus.maintenancemanagement.infrastructure.adapters;

import com.acme.motus.maintenancemanagement.domain.model.aggregates.MaintenanceOrder;
import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceStatus;
import com.acme.motus.maintenancemanagement.domain.repositories.MaintenanceOrderRepository;
import com.acme.motus.maintenancemanagement.infrastructure.assemblers.MaintenanceOrderPersistenceAssembler;
import com.acme.motus.maintenancemanagement.infrastructure.entities.MaintenanceOrderPersistenceEntity;
import com.acme.motus.maintenancemanagement.infrastructure.repositories.MaintenanceOrderPersistenceRepository;
import com.acme.motus.shared.infrastructure.events.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * JPA adapter for the domain {@link MaintenanceOrderRepository} port.
 * After save() it registers the scheduling event for new orders and publishes all pending events.
 */
@Component
@RequiredArgsConstructor
public class MaintenanceOrderRepositoryImpl implements MaintenanceOrderRepository {

    private final MaintenanceOrderPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public MaintenanceOrder save(MaintenanceOrder order) {
        boolean isNew = order.getId() == null;
        MaintenanceOrderPersistenceEntity entity;
        if (isNew) {
            entity = MaintenanceOrderPersistenceAssembler.toPersistenceFromDomain(order);
        } else {
            entity = persistenceRepository.findById(order.getId())
                    .orElseThrow(() -> new NoSuchElementException("Maintenance order not found: " + order.getId()));
            MaintenanceOrderPersistenceAssembler.copyToPersistence(order, entity);
        }
        MaintenanceOrderPersistenceEntity saved = persistenceRepository.save(entity);
        MaintenanceOrder savedOrder = MaintenanceOrderPersistenceAssembler.toDomainFromPersistence(saved);
        if (isNew) {
            savedOrder.onCreated();
        }
        domainEventPublisher.publishAll(order);
        domainEventPublisher.publishAll(savedOrder);
        return savedOrder;
    }

    @Override
    public Optional<MaintenanceOrder> findById(Long id) {
        return persistenceRepository.findById(id).map(MaintenanceOrderPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<MaintenanceOrder> findAll() {
        return persistenceRepository.findAllByOrderByScheduledDateDescIdDesc().stream()
                .map(MaintenanceOrderPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public List<MaintenanceOrder> findByStatus(MaintenanceStatus status) {
        return persistenceRepository.findByStatusOrderByScheduledDateDescIdDesc(status).stream()
                .map(MaintenanceOrderPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public List<MaintenanceOrder> findByVehicleId(Long vehicleId) {
        return persistenceRepository.findByVehicleIdOrderByScheduledDateDescIdDesc(vehicleId).stream()
                .map(MaintenanceOrderPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }
}
