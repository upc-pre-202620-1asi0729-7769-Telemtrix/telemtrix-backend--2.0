package com.acme.motus.inspectionmanagement.interfaces.rest.transform;

import com.acme.motus.inspectionmanagement.domain.model.commands.CreateInspectionCommand;
import com.acme.motus.inspectionmanagement.domain.model.embeddables.InspectionItem;
import com.acme.motus.inspectionmanagement.interfaces.rest.resources.CreateInspectionResource;

import java.util.List;

public final class CreateInspectionCommandFromResourceAssembler {

    private CreateInspectionCommandFromResourceAssembler() {
    }

    /**
     * @param inspectorId the resolved inspector (from the JWT for drivers), never taken blindly from the body
     */
    public static CreateInspectionCommand toCommandFromResource(CreateInspectionResource resource, Long inspectorId) {
        List<InspectionItem> items = resource.items().stream()
                .map(item -> new InspectionItem(item.name(), item.status()))
                .toList();
        return new CreateInspectionCommand(
                resource.vehicleId(),
                inspectorId,
                resource.date(),
                items,
                resource.observations());
    }
}
