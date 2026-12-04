package com.acme.motus.inspectionmanagement.domain.model.commands;

import com.acme.motus.inspectionmanagement.domain.model.embeddables.InspectionItem;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.List;

/**
 * Registers an inspection. When date is null the server time is used.
 */
public record CreateInspectionCommand(
        Long vehicleId,
        Long inspectorId,
        @Nullable Instant date,
        List<InspectionItem> items,
        @Nullable String observations) {

    public CreateInspectionCommand {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
        if (inspectorId == null || inspectorId <= 0) {
            throw new IllegalArgumentException("Inspector id must be a positive number");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("An inspection requires at least one item");
        }
        items = List.copyOf(items);
    }
}
