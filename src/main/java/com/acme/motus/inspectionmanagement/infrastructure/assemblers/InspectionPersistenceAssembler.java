package com.acme.motus.inspectionmanagement.infrastructure.assemblers;

import com.acme.motus.inspectionmanagement.domain.model.aggregates.Inspection;
import com.acme.motus.inspectionmanagement.domain.model.embeddables.InspectionItem;
import com.acme.motus.inspectionmanagement.infrastructure.entities.InspectionItemEmbeddable;
import com.acme.motus.inspectionmanagement.infrastructure.entities.InspectionPersistenceEntity;

import java.util.List;

/**
 * Maps between the Inspection aggregate and its JPA entity.
 */
public final class InspectionPersistenceAssembler {

    private InspectionPersistenceAssembler() {
    }

    public static Inspection toDomainFromPersistence(InspectionPersistenceEntity entity) {
        List<InspectionItem> items = entity.getItems().stream()
                .map(item -> new InspectionItem(item.getName(), item.getStatus()))
                .toList();
        return Inspection.reconstitute(
                entity.getId(),
                entity.getVehicleId(),
                entity.getInspectorId(),
                entity.getDate(),
                items,
                entity.getObservations());
    }

    public static InspectionPersistenceEntity toPersistenceFromDomain(Inspection inspection) {
        InspectionPersistenceEntity entity = new InspectionPersistenceEntity();
        copyToPersistence(inspection, entity);
        return entity;
    }

    /**
     * Copies the aggregate state into an existing (managed) entity, keeping its identity and audit fields.
     */
    public static void copyToPersistence(Inspection inspection, InspectionPersistenceEntity entity) {
        entity.setVehicleId(inspection.getVehicleId());
        entity.setInspectorId(inspection.getInspectorId());
        entity.setDate(inspection.getDate());
        entity.setObservations(inspection.getObservations());
        entity.getItems().clear();
        inspection.getItems().forEach(item ->
                entity.getItems().add(new InspectionItemEmbeddable(item.name(), item.status())));
    }
}
