package com.acme.motus.inspectionmanagement.interfaces.rest.transform;

import com.acme.motus.inspectionmanagement.domain.model.aggregates.Inspection;
import com.acme.motus.inspectionmanagement.interfaces.rest.resources.InspectionItemResource;
import com.acme.motus.inspectionmanagement.interfaces.rest.resources.InspectionResource;

import java.util.List;

public final class InspectionResourceFromEntityAssembler {

    private InspectionResourceFromEntityAssembler() {
    }

    public static InspectionResource toResourceFromEntity(Inspection inspection) {
        List<InspectionItemResource> items = inspection.getItems().stream()
                .map(item -> new InspectionItemResource(item.name(), item.status()))
                .toList();
        return new InspectionResource(
                inspection.getId(),
                inspection.getVehicleId(),
                inspection.getInspectorId(),
                inspection.getDate(),
                items,
                inspection.getObservations(),
                inspection.hasFailures());
    }
}
