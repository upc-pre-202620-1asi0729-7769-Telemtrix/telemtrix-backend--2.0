package com.acme.motus.fleetmanagement.domain.model.aggregates;

import com.acme.motus.fleetmanagement.domain.model.events.VehicleCreatedEvent;
import com.acme.motus.fleetmanagement.domain.model.valueobjects.Plate;
import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;
import com.acme.motus.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.time.Year;
import java.util.Objects;

/**
 * Vehicle aggregate root.
 * Status transitions are only possible through business methods.
 */
@NullMarked
@Getter
public class Vehicle extends AbstractDomainAggregateRoot {

    private static final int MIN_YEAR = 1950;

    private @Nullable Long id;
    private Plate plate;
    private String brand;
    private String model;
    private int year;
    private int odometer;
    private VehicleStatus status;

    private Vehicle(@Nullable Long id,
                    Plate plate,
                    String brand,
                    String model,
                    int year,
                    int odometer,
                    VehicleStatus status) {
        this.id = id;
        this.plate = Objects.requireNonNull(plate, "plate is required");
        this.brand = requireText(brand, "Brand", 60);
        this.model = requireText(model, "Model", 60);
        this.year = requireYear(year);
        this.odometer = requireOdometer(odometer);
        this.status = Objects.requireNonNull(status, "status is required");
    }

    /**
     * Creates a brand-new vehicle (no identity yet). Defaults to AVAILABLE when status is null.
     */
    public static Vehicle create(Plate plate,
                                 String brand,
                                 String model,
                                 int year,
                                 int odometer,
                                 @Nullable VehicleStatus status) {
        return new Vehicle(null, plate, brand, model, year, odometer,
                status == null ? VehicleStatus.AVAILABLE : status);
    }

    /**
     * Rebuilds a vehicle from persisted state. Registers no events.
     */
    public static Vehicle reconstitute(Long id,
                                       Plate plate,
                                       String brand,
                                       String model,
                                       int year,
                                       int odometer,
                                       VehicleStatus status) {
        Objects.requireNonNull(id, "id is required to reconstitute a Vehicle");
        return new Vehicle(id, plate, brand, model, year, odometer, status);
    }

    /**
     * Called by the repository adapter once the identity has been assigned, to register the creation event.
     */
    public void onCreated() {
        Objects.requireNonNull(id, "id must be assigned before onCreated()");
        registerDomainEvent(new VehicleCreatedEvent(id, plate.value(), status, Instant.now()));
    }

    public void updateDetails(Plate newPlate, String newBrand, String newModel, int newYear) {
        this.plate = Objects.requireNonNull(newPlate, "plate is required");
        this.brand = requireText(newBrand, "Brand", 60);
        this.model = requireText(newModel, "Model", 60);
        this.year = requireYear(newYear);
    }

    /**
     * The odometer can never go backwards.
     */
    public void updateOdometer(int newOdometer) {
        requireOdometer(newOdometer);
        if (newOdometer < this.odometer) {
            throw new IllegalStateException(
                    "Odometer cannot decrease (current: " + this.odometer + ", requested: " + newOdometer + ")");
        }
        this.odometer = newOdometer;
    }

    public void sendToMaintenance() {
        if (status == VehicleStatus.IN_MAINTENANCE) {
            throw new IllegalStateException("Vehicle is already in maintenance");
        }
        this.status = VehicleStatus.IN_MAINTENANCE;
    }

    public void returnToService() {
        if (status == VehicleStatus.AVAILABLE) {
            throw new IllegalStateException("Vehicle is already available");
        }
        this.status = VehicleStatus.AVAILABLE;
    }

    public void markOutOfService() {
        if (status == VehicleStatus.OUT_OF_SERVICE) {
            throw new IllegalStateException("Vehicle is already out of service");
        }
        this.status = VehicleStatus.OUT_OF_SERVICE;
    }

    /**
     * Applies the target status through the matching business method.
     */
    public void changeStatus(VehicleStatus target) {
        Objects.requireNonNull(target, "target status is required");
        switch (target) {
            case AVAILABLE -> returnToService();
            case IN_MAINTENANCE -> sendToMaintenance();
            case OUT_OF_SERVICE -> markOutOfService();
        }
    }

    public boolean isAvailable() {
        return status == VehicleStatus.AVAILABLE;
    }

    private static String requireText(@Nullable String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(field + " must not exceed " + maxLength + " characters");
        }
        return trimmed;
    }

    private static int requireYear(int year) {
        int maxYear = Year.now().getValue() + 1;
        if (year < MIN_YEAR || year > maxYear) {
            throw new IllegalArgumentException("Year must be between " + MIN_YEAR + " and " + maxYear);
        }
        return year;
    }

    private static int requireOdometer(int odometer) {
        if (odometer < 0) {
            throw new IllegalArgumentException("Odometer must be zero or greater");
        }
        return odometer;
    }
}
