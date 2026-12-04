-- =====================================================================
-- Motus Fleet Platform - seed data (MySQL 8)
--
-- Runs on every startup when spring.sql.init.mode=always (dev profile),
-- AFTER Hibernate has created/updated the schema
-- (spring.jpa.defer-datasource-initialization=true).
--
-- Idempotent: every row has a fixed id and uses INSERT IGNORE, so restarting
-- never duplicates data and never overwrites changes made through the API.
-- Side effect: a seeded row that you DELETE through the API is re-created on
-- the next restart. Use the prod profile (sql.init.mode=never) to disable it.
--
-- Passwords are BCrypt hashes (cost 10) of "123456". Timestamps are UTC.
-- =====================================================================

-- ---------------------------------------------------------------------
-- USERS (iam)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO users (id, email, password_hash, name, role, license_number, employee_code, created_at, updated_at)
VALUES
    (1, 'conductor@motus.com', '$2b$10$POBUO16fYV8DUqwXGuzIOe0Mc7MfeeXojz0wzEW4U0XoeKSjsrMQO', 'Kevin López', 'DRIVER', 'Q12345678', NULL, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (2, 'jefe@motus.com', '$2b$10$ivaKV/p4QWy8qoPJGWMrAuQjUH1gusg3UBc84iJX1xQxlUP71mOdK', 'María Torres', 'FLEET_MANAGER', NULL, 'EMP-001', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));

-- ---------------------------------------------------------------------
-- VEHICLES (fleet-management)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO vehicles (id, plate, brand, model, model_year, odometer, status, created_at, updated_at)
VALUES
    (1, 'ABC-123',   'Toyota',    'Hiace', 2020, 45000,  'AVAILABLE',      UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (2, 'XYZ-789',   'Hyundai',   'Porter', 2019, 82000,  'IN_MAINTENANCE', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (3, 'DEF-456',   'Chevrolet', 'N300',  2021, 21000,  'AVAILABLE',      UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (4, 'GHI-01222', 'Kia',       'K2700', 2018, 120000, 'OUT_OF_SERVICE', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));

-- ---------------------------------------------------------------------
-- TELEMETRY (vehicle-operations)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO telemetries (id, vehicle_id, `timestamp`, latitude, longitude, speed, fuel_level, engine_temperature, created_at, updated_at)
VALUES
    (1, 1, '2023-10-27 12:00:00.000000', -12.0464, -77.0428, 60, 75, 90, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (2, 3, '2023-10-27 12:05:00.000000', -12.0564, -77.0528, 45, 50, 88, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));

-- ---------------------------------------------------------------------
-- INCIDENTS (incident-management)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO incidents (id, vehicle_id, driver_id, description, severity, incident_date, created_at, updated_at)
VALUES
    (1, 2, 1, 'Fuga de aceite en el motor', 'HIGH', '2023-10-25 08:30:00.000000', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (2, 1, 1, 'Luz trasera rota',           'LOW',  '2023-10-26 14:15:00.000000', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));

-- ---------------------------------------------------------------------
-- INSPECTIONS (inspection-management)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO inspections (id, vehicle_id, inspector_id, inspection_date, observations, created_at, updated_at)
VALUES
    (1, 1, 1, '2023-10-09 19:24:00.000000', 'Todo en orden',                  UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (2, 3, 1, '2023-10-27 07:30:00.000000', 'Pastillas de freno desgastadas', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));

INSERT IGNORE INTO inspection_items (inspection_id, item_order, name, status)
VALUES
    (1, 0, 'Frenos',  'OK'),
    (1, 1, 'Luces',   'OK'),
    (2, 0, 'Frenos',  'FAIL'),
    (2, 1, 'Llantas', 'OK');

-- ---------------------------------------------------------------------
-- MAINTENANCE ORDERS (maintenance-management)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO maintenance_orders (id, vehicle_id, maintenance_type, description, scheduled_date, cost, status, created_at, updated_at)
VALUES
    (1, 2, 'CORRECTIVE', 'Reparación de fuga de aceite',  '2023-10-28 09:00:00.000000', 250.00, 'PENDING', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (2, 3, 'PREVENTIVE', 'Cambio de pastillas de freno',  '2023-10-29 10:00:00.000000', 120.00, 'PENDING', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));
