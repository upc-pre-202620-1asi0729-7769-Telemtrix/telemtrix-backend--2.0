package com.acme.motus.inspectionmanagement.domain.model.embeddables;

import com.acme.motus.inspectionmanagement.domain.model.valueobjects.CheckStatus;

/**
 * A checked element of an inspection (for example "Frenos" with status OK).
 */
public record InspectionItem(String name, CheckStatus status) {

    public InspectionItem {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Inspection item name is required");
        }
        name = name.trim();
        if (name.length() > 100) {
            throw new IllegalArgumentException("Inspection item name must not exceed 100 characters");
        }
        if (status == null) {
            throw new IllegalArgumentException("Inspection item status is required");
        }
    }

    public boolean isFailed() {
        return status == CheckStatus.FAIL;
    }
}
