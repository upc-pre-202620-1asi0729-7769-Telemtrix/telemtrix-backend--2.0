# Motus Fleet Platform — Backend

REST API for fleet management: vehicles, live telemetry, incidents, inspections and maintenance orders.
Built with **Spring Boot 4.1.2 + Java 27 + MySQL 8**, following **DDD + CQRS + Hexagonal architecture**
(no MediatR, no MapStruct).

The Angular frontend (`motus-frontend`, `http://localhost:4200`) lives in a separate repository and talks to this API only over HTTP.

## Requirements

| Tool    | Version |
|---------|---------|
| JDK     | 27      |
| MySQL   | 8+      |
| Maven   | 3.9+    |

> The Maven wrapper files (`mvnw`, `mvnw.cmd`, `.mvn/`) are not committed. Generate them once from the project root:
> `mvn wrapper:wrapper`. After that, use `./mvnw` everywhere.

## Database

```sql
CREATE DATABASE motus;
```

The dev profile also sets `createDatabaseIfNotExist=true`, so this step is optional as long as the MySQL user may create databases.
Hibernate creates and updates the tables (`ddl-auto=update`) and `data.sql` loads the seed data.

## Environment variables

All have defaults for local development.

| Variable                | Default                         | Description                                                         |
|-------------------------|---------------------------------|---------------------------------------------------------------------|
| `SPRING_PROFILES_ACTIVE`| `dev`                           | `dev` (auto-DDL + seed) or `prod` (validate only, no seed)          |
| `SERVER_PORT`           | `8080`                          | HTTP port                                                           |
| `DATABASE_URL`          | `localhost`                     | MySQL **host** (not a full JDBC URL)                                |
| `DATABASE_PORT`         | `3306`                          | MySQL port                                                          |
| `DATABASE_NAME`         | `motus`                         | Database name                                                       |
| `DATABASE_USERNAME`     | `root`                          | MySQL user                                                          |
| `DATABASE_PASSWORD`     | `password`                      | MySQL password                                                      |
| `JWT_SECRET`            | dev placeholder                 | HS256 secret, **at least 32 bytes**. Always override in production  |
| `JWT_EXPIRATION_DAYS`   | `7`                             | Token lifetime in days                                              |
| `CORS_ALLOWED_ORIGINS`  | `http://localhost:4200`         | Comma-separated list of allowed origins                             |

In the `prod` profile `DATABASE_URL`, `DATABASE_NAME`, `DATABASE_USERNAME` and `DATABASE_PASSWORD` are mandatory and the schema must already exist.

## Run

```bash
export DATABASE_PASSWORD=your_mysql_password
./mvnw clean spring-boot:run
```

On Windows PowerShell: `$env:DATABASE_PASSWORD="your_mysql_password"; ./mvnw clean spring-boot:run`

- API base URL: `http://localhost:8080/api/v1`
- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

To call protected endpoints from Swagger UI: sign in with `POST /api/v1/tokens`, copy the `token`, click **Authorize** and paste it (without `Bearer `).

## Test credentials (seed data)

| Email                 | Password | Role            | Name         | Extra                     |
|-----------------------|----------|-----------------|--------------|---------------------------|
| `conductor@motus.com` | `123456` | `DRIVER`        | Kevin López  | License `Q12345678`       |
| `jefe@motus.com`      | `123456` | `FLEET_MANAGER` | María Torres | Employee code `EMP-001`   |

Seed data (`src/main/resources/data.sql`): 2 users, 4 vehicles (ABC-123, XYZ-789, DEF-456, GHI-01222), 2 incidents,
2 inspections, 2 maintenance orders and 2 telemetry readings. It is idempotent (`INSERT IGNORE` with fixed ids), so
restarting does not duplicate rows. A seeded row deleted through the API comes back on the next restart; use the `prod`
profile to disable seeding.

## Authentication

Send `Authorization: Bearer <token>` on every request except the public ones. JWT claims: `sub` (email), `role`, `userId`, `name`.
Errors follow **RFC 9457** (`application/problem+json`) with an extra `code` property and, for validation errors, an `errors` map.
Messages are localized: send `Accept-Language: es` for Spanish (English by default).

| Status | Meaning                                                                 |
|--------|-------------------------------------------------------------------------|
| 400    | Malformed body or validation error                                      |
| 401    | Missing/invalid token, or wrong credentials on sign-in                  |
| 403    | Authenticated but the role is not allowed                               |
| 404    | Resource not found                                                      |
| 409    | Conflict (email or plate already registered)                            |
| 422    | Business rule violation (invalid status transition, odometer decrease)  |

## Endpoints

"Both" means `DRIVER` and `FLEET_MANAGER`. Every endpoint except the two public ones requires a valid JWT.

### Authentication and users (`iam`)

| Method | Route                       | Role required                    | Description                                                    |
|--------|-----------------------------|----------------------------------|----------------------------------------------------------------|
| POST   | `/api/v1/tokens`            | Public                           | Sign in; returns the user profile and the JWT                  |
| POST   | `/api/v1/users`             | Public                           | Register a user (DRIVER needs `licenseNumber`, FLEET_MANAGER needs `employeeCode`) |
| GET    | `/api/v1/users`             | `FLEET_MANAGER`                  | List all users                                                 |
| GET    | `/api/v1/users/{id}`        | `FLEET_MANAGER` or the user itself | Get a user by id                                             |
| GET    | `/api/v1/users/by-email?email=` | `FLEET_MANAGER` or the user itself | Get a user by email                                        |

### Vehicles (`fleet-management`)

| Method | Route                          | Role required   | Description                                                    |
|--------|--------------------------------|-----------------|----------------------------------------------------------------|
| POST   | `/api/v1/vehicles`             | `FLEET_MANAGER` | Register a vehicle (unique plate; status defaults to AVAILABLE) |
| GET    | `/api/v1/vehicles`             | Both            | List vehicles; optional `?status=AVAILABLE\|IN_MAINTENANCE\|OUT_OF_SERVICE` |
| GET    | `/api/v1/vehicles/{id}`        | Both            | Get a vehicle by id                                            |
| PUT    | `/api/v1/vehicles/{id}`        | `FLEET_MANAGER` | Update plate, brand, model, year and (optionally) odometer; the odometer cannot decrease |
| PATCH  | `/api/v1/vehicles/{id}/status` | `FLEET_MANAGER` | Change the status; moving to the current status returns 422    |
| DELETE | `/api/v1/vehicles/{id}`        | `FLEET_MANAGER` | Delete a vehicle                                               |

### Telemetry (`vehicle-operations`)

| Method | Route                                         | Role required   | Description                                                     |
|--------|-----------------------------------------------|-----------------|-----------------------------------------------------------------|
| POST   | `/api/v1/telemetry`                           | Both            | Ingest a reading (fuel 0-100, temperature 0-200, vehicle must exist) |
| GET    | `/api/v1/telemetry/vehicle/{vehicleId}?page=&size=` | Both      | Readings of a vehicle, newest first, paginated (`page` from 0, `size` 1-100, default 20) |
| GET    | `/api/v1/telemetry/vehicle/{vehicleId}/latest`| Both            | Most recent reading of a vehicle (404 if none)                  |

### Incidents (`incident-management`)

| Method | Route                                  | Role required   | Description                                                              |
|--------|----------------------------------------|-----------------|--------------------------------------------------------------------------|
| POST   | `/api/v1/incidents`                    | Both            | Report an incident. Drivers are recorded as themselves (id from the JWT); managers may send `driverId` |
| GET    | `/api/v1/incidents?vehicleId=&severity=&status=` | Both | List incidents, newest first; optional filters `vehicleId`, `severity` (`LOW\|MEDIUM\|HIGH`) and `status` (`OPEN\|IN_MAINTENANCE\|RESOLVED`) |
| GET    | `/api/v1/incidents/{id}`               | Both            | Get an incident by id                                                    |
| PUT    | `/api/v1/incidents/{id}/maintenance-order` | `FLEET_MANAGER` | Give maintenance: body `{ "maintenanceOrderId": 3 }` links the order and moves the incident to `IN_MAINTENANCE` (409 if already resolved) |
| PATCH  | `/api/v1/incidents/{id}/resolve`       | `FLEET_MANAGER` | Mark the incident as `RESOLVED` (409 if already resolved). Nothing resolves incidents automatically |
| DELETE | `/api/v1/incidents/{id}`               | `FLEET_MANAGER` | Delete an incident                                                       |

Incident status: `OPEN` (just reported) → `IN_MAINTENANCE` (order linked) → `RESOLVED`. Drivers report; only fleet managers change the status. The new columns `status` and `maintenance_order_id` are nullable, so rows created before them are read as `OPEN` (`ddl-auto=update` adds the columns on startup).

### Inspections (`inspection-management`)

| Method | Route                                 | Role required   | Description                                                              |
|--------|---------------------------------------|-----------------|--------------------------------------------------------------------------|
| POST   | `/api/v1/inspections`                 | Both            | Register an inspection with items `[{name, status: OK\|FAIL}]`. Drivers are recorded as the inspector (id from the JWT); managers may send `inspectorId` |
| GET    | `/api/v1/inspections?vehicleId=`      | Both            | List inspections, newest first; optional filter `vehicleId`              |
| GET    | `/api/v1/inspections/{id}`            | Both            | Get an inspection by id                                                  |

### Maintenance orders (`maintenance-management`)

| Method | Route                                   | Role required   | Description                                                              |
|--------|-----------------------------------------|-----------------|--------------------------------------------------------------------------|
| POST   | `/api/v1/maintenance-orders`            | `FLEET_MANAGER` | Schedule an order (always starts as PENDING)                             |
| GET    | `/api/v1/maintenance-orders?status=`    | Both            | List orders; optional filter `status` (`PENDING\|IN_PROGRESS\|COMPLETED`) |
| GET    | `/api/v1/maintenance-orders/{id}`       | Both            | Get an order by id                                                       |
| PATCH  | `/api/v1/maintenance-orders/{id}/status`| `FLEET_MANAGER` | Move the order through its lifecycle (see below)                         |

**Maintenance lifecycle**

| Transition                | Effect on the vehicle                                  |
|---------------------------|--------------------------------------------------------|
| `PENDING` → `IN_PROGRESS` | Vehicle is sent to maintenance (`IN_MAINTENANCE`)      |
| `IN_PROGRESS` → `COMPLETED` | Vehicle is returned to service (`AVAILABLE`)         |
| `IN_PROGRESS` → `PENDING` | Aborts the work in progress; the vehicle is not changed |
| any other transition      | `422 Unprocessable Entity`                             |

## CORS

CORS is enabled for the Angular dev server: **`http://localhost:4200`** is allowed for `GET, POST, PUT, PATCH, DELETE, OPTIONS`
with any header. To allow more origins set `CORS_ALLOWED_ORIGINS` (comma separated). Authentication uses the `Authorization`
header, not cookies, so credentials are not enabled.

## Architecture

Seven bounded contexts under `com.acme.motus`. Each business context has four layers
(`domain`, `application`, `infrastructure`, `interfaces`). Contexts talk to each other **only through ACL facades**
(`FleetContextFacade`, `IamContextFacade`), never through each other's entities.

| Bounded context          | Java package                         | Contains                                              |
|--------------------------|--------------------------------------|-------------------------------------------------------|
| `iam`                    | `com.acme.motus.iam`                 | Users, roles (DRIVER, FLEET_MANAGER), JWT sign-in, BCrypt, security configuration, `IamContextFacade` |
| `fleet-management`       | `com.acme.motus.fleetmanagement`     | Vehicle, Plate, VehicleStatus, `FleetContextFacade`   |
| `vehicle-operations`     | `com.acme.motus.vehicleoperations`   | Telemetry (live vehicle operation)                    |
| `incident-management`    | `com.acme.motus.incidentmanagement`  | Incident, Severity, IncidentStatus                    |
| `inspection-management`  | `com.acme.motus.inspectionmanagement`| Inspection, InspectionItem, CheckStatus               |
| `maintenance-management`| `com.acme.motus.maintenancemanagement`| MaintenanceOrder, MaintenanceType, MaintenanceStatus |
| `shared`                 | `com.acme.motus.shared`              | Technical kernel (see below)                          |

(Java packages cannot contain hyphens, hence `fleetmanagement` for `fleet-management`, and so on.)

```
com.acme.motus.<context>
├── domain          pure Java: aggregates, value objects, commands, queries, events, repository ports
├── application     command/query services, event handlers, ACL facades, internal implementations
├── infrastructure  JPA entities, Spring Data repositories, persistence assemblers, repository adapters
└── interfaces      REST controllers, resources (records), resource assemblers
```

**Shared kernel** (`shared/`): `Result<T,E>` and `ApplicationError`, `AbstractDomainAggregateRoot`, `GlobalExceptionHandler`
(RFC 9457), `ProblemDetailFromApplicationErrorAssembler`, `ResponseEntityAssembler`, `MessageResource`, `PageResource`,
`AuditableAbstractPersistenceEntity`, `SnakeCaseWithPluralizedTablePhysicalNamingStrategy`, `LocaleConfiguration` (en + es),
`DomainEventPublisher`, `OpenApiConfiguration` (with `bearerAuth`) and `VirtualThreadsConfiguration`.

**Conventions**: command services return `Result<T, ApplicationError>`; query services return `Optional<T>` or `List<T>`;
aggregates have no public setters and are rebuilt with `reconstitute(...)`; domain events are registered with
`registerDomainEvent(...)` and published by the repository adapter after `save()`.

## Project files

```
motus-backend/
├── pom.xml
├── README.md
├── motus.http                     REST Client (VS Code) examples for every endpoint
└── src/main/resources/
    ├── application.properties / application-dev.properties / application-prod.properties
    ├── data.sql                   seed data (dev profile)
    └── messages*.properties, ValidationMessages*.properties   (en + es)
```

## Testing the API quickly

Open `motus.http` in VS Code with the [REST Client](https://marketplace.visualstudio.com/items?itemName=humao.rest-client)
extension and run the requests from top to bottom: they share tokens and ids through named requests.
