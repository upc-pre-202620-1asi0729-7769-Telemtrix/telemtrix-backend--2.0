package com.acme.motus.inspectionmanagement.domain.model.aggregates;

import com.acme.motus.inspectionmanagement.domain.model.embeddables.InspectionItem;
import com.acme.motus.inspectionmanagement.domain.model.events.InspectionCompletedEvent;
import com.acme.motus.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Inspection performed on a vehicle by an inspector, with a list of checked items.
 * References to the vehicle and the inspector are kept by id only (other bounded contexts).
 */
@NullMarked
public class Inspection extends AbstractDomainAggregateRoot {

    private static final int MAX_OBSERVATIONS = 1000;

    @Getter
    private @Nullable Long id;
    @Getter
    private final Long vehicleId;
    @Getter
    private final Long inspectorId;
    @Getter
    private final Instant date;
    @Getter
    private @Nullable String observations;
    private final List<InspectionItem> items = new ArrayList<>();

    private Inspection(@Nullable Long id,
                       Long vehicleId,
                       Long inspectorId,
                       Instant date,
                       List<InspectionItem> items,
                       @Nullable String observations) {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
        if (inspectorId == null || inspectorId <= 0) {
            throw new IllegalArgumentException("Inspector id must be a positive number");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("An inspection requires at least one item");
        }
        this.id = id;
        this.vehicleId = vehicleId;
        this.inspectorId = inspectorId;
        this.date = Objects.requireNonNull(date, "date is required");
        this.observations = normalizeObservations(observations);
        items.forEach(this::appendItem);
    }

    /**
     * Creates a new inspection (no identity yet). When date is null the current instant is used.
     */
    public static Inspection create(Long vehicleId,
                                    Long inspectorId,
                                    @Nullable Instant date,
                                    List<InspectionItem> items,
                                    @Nullable String observations) {
        return new Inspection(null, vehicleId, inspectorId,
                date == null ? Instant.now() : date, items, observations);
    }

    /**
     * Rebuilds an inspection from persisted state. Registers no events.
     */
    public static Inspection reconstitute(Long id,
                                          Long vehicleId,
                                          Long inspectorId,
                                          Instant date,
                                          List<InspectionItem> items,
                                          @Nullable String observations) {
        Objects.requireNonNull(id, "id is required to reconstitute an Inspection");
        return new Inspection(id, vehicleId, inspectorId, date, items, observations);
    }

    /**
     * Called by the repository adapter once the identity has been assigned, to register the completion event.
     */
    public void onCreated() {
        Objects.requireNonNull(id, "id must be assigned before onCreated()");
        registerDomainEvent(new InspectionCompletedEvent(id, vehicleId, inspectorId, hasFailures(), Instant.now()));
    }

    /**
     * Adds a checked item. Item names must be unique (case-insensitive).
     */
    public void addItem(InspectionItem item) {
        appendItem(item);
    }

    /**
     * Removes an item by name. An inspection must keep at least one item.
     */
    public void removeItem(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Inspection item name is required");
        }
        InspectionItem existing = items.stream()
                .filter(item -> item.name().equalsIgnoreCase(name.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Inspection item not found: " + name));
        if (items.size() == 1) {
            throw new IllegalStateException("An inspection must keep at least one item");
        }
        items.remove(existing);
    }

    public List<InspectionItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean hasFailures() {
        return items.stream().anyMatch(InspectionItem::isFailed);
    }

    private void appendItem(InspectionItem item) {
        Objects.requireNonNull(item, "item is required");
        boolean duplicated = items.stream().anyMatch(existing -> existing.name().equalsIgnoreCase(item.name()));
        if (duplicated) {
            throw new IllegalStateException("Duplicated inspection item: " + item.name());
        }
        items.add(item);
    }

    private static @Nullable String normalizeObservations(@Nullable String observations) {
        if (observations == null || observations.isBlank()) {
            return null;
        }
        String trimmed = observations.trim();
        if (trimmed.length() > MAX_OBSERVATIONS) {
            throw new IllegalArgumentException("Observations must not exceed " + MAX_OBSERVATIONS + " characters");
        }
        return trimmed;
    }
}
