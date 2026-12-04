package com.acme.motus.incidentmanagement.infrastructure.adapters;

import com.acme.motus.incidentmanagement.domain.model.aggregates.Incident;
import com.acme.motus.incidentmanagement.domain.model.valueobjects.Severity;
import com.acme.motus.incidentmanagement.domain.repositories.IncidentRepository;
import com.acme.motus.incidentmanagement.infrastructure.assemblers.IncidentPersistenceAssembler;
import com.acme.motus.incidentmanagement.infrastructure.entities.IncidentPersistenceEntity;
import com.acme.motus.incidentmanagement.infrastructure.repositories.IncidentPersistenceRepository;
import com.acme.motus.shared.infrastructure.events.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * JPA adapter for the domain {@link IncidentRepository} port.
 * Description, severity, vehicle and driver never change after reporting; only status and the linked order do.
 */
@Component
@RequiredArgsConstructor
public class IncidentRepositoryImpl implements IncidentRepository {

    private final IncidentPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public Incident save(Incident incident) {
        if (incident.getId() != null) {
            IncidentPersistenceEntity existing = persistenceRepository.findById(incident.getId())
                    .orElseThrow(() -> new NoSuchElementException("Incident not found: " + incident.getId()));
            IncidentPersistenceAssembler.copyToPersistence(incident, existing);
            return IncidentPersistenceAssembler.toDomainFromPersistence(persistenceRepository.save(existing));
        }
        IncidentPersistenceEntity saved =
                persistenceRepository.save(IncidentPersistenceAssembler.toPersistenceFromDomain(incident));
        Incident savedIncident = IncidentPersistenceAssembler.toDomainFromPersistence(saved);
        savedIncident.onCreated();
        domainEventPublisher.publishAll(incident);
        domainEventPublisher.publishAll(savedIncident);
        return savedIncident;
    }

    @Override
    public Optional<Incident> findById(Long id) {
        return persistenceRepository.findById(id).map(IncidentPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<Incident> findAll() {
        return persistenceRepository.findAllByOrderByDateDescIdDesc().stream()
                .map(IncidentPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public List<Incident> findByVehicleId(Long vehicleId) {
        return persistenceRepository.findByVehicleIdOrderByDateDescIdDesc(vehicleId).stream()
                .map(IncidentPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public List<Incident> findBySeverity(Severity severity) {
        return persistenceRepository.findBySeverityOrderByDateDescIdDesc(severity).stream()
                .map(IncidentPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public boolean existsById(Long id) {
        return persistenceRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        persistenceRepository.deleteById(id);
    }
}
