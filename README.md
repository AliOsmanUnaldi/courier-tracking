## Quick Start

### Docker
```bash
docker build -t courier-tracking .
docker run --rm -p 8080:8080 courier-tracking
```

### Local
```bash
chmod +x run.sh
./run.sh
```

# Courier Tracking Service

This project is a Spring Boot backend service that processes real-time location
data received from couriers, detects entrances to predefined stores, prevents
duplicate entrances, and calculates the total distance traveled per courier.

---

## Core Features

- Receiving courier location updates via REST API
- Calculating distances to stores
- Creating an entrance record when a courier enters a store for the first time
- Preventing repeated entrances to the same store
- Calculating the total distance traveled per courier
- Graceful shutdown support

---

## Architectural Approach

The project is designed using a layered architecture:

- Controller (API)  
  Handles HTTP requests and does not contain business logic.

- Service / Domain Logic  
  Business rules such as distance calculation, store proximity detection,
  and entrance control are implemented in this layer.

- Repository / Data Access  
  Access to domain data is abstracted in this layer.

This approach improves code readability, simplifies testing, and provides a solid
foundation for future extensions.

---

## Loading Stores at Application Startup

When the application starts, store data is loaded into memory using a manual
cache-like structure. This decision was made within the scope of an MVP to:

- bring the system up quickly,
- keep dependencies limited,
- present the location processing flow in a clear and simple way.

As the number of stores increases or store data becomes more dynamic, this
approach can be replaced with a caching solution such as Redis, using:

- the cache-aside pattern,
- TTL and invalidation strategies,
- a centralized and scalable architecture.

---

## Design Patterns Used

Some design patterns are deliberately used in this project:

- Strategy Pattern  
  Used to abstract the distance calculation algorithm. Haversine is used as the
  default implementation. This allows alternative distance calculation methods
  to be added easily.

- Observer Pattern (Domain Events / Spring Events)  
  Actions triggered after a store entrance is detected (such as log creation)
  are decoupled using an observer-style domain event mechanism. This approach
  isolates side effects from core business logic and allows the system to be
  extended toward asynchronous processing or messaging-based architectures
  in the future.

- Layered Architecture  
  Separating controller, service, and data access layers isolates business logic
  from the HTTP layer.

---

## Repository Approach (Store and Other Domains)

The repository implementation for the Store domain is handled differently as a
sample within the scope of the MVP. Store data is loaded at application startup
and kept in memory.

The reasons for this approach are:
- focusing the project on distance calculation and entrance detection,
- avoiding unnecessary database overhead at the MVP stage,
- keeping the core business rules simple and clear.

For other domain components, a standard approach is followed and data is accessed
via JPA repositories. This structure can later be unified under a single
repository standard, including the Store domain if needed.

---

## Distance Calculation

The distance between two coordinate points is calculated using the Haversine
algorithm. The result is expressed in meters and represents the real-world
distance between locations.

---

## Technologies Used

- Java 17
- Spring Boot
- Maven
- JUnit and Mockito
- Docker

---

## Idempotency (Location Ingest)

The location ingest endpoint is protected with an in-memory idempotency mechanism to prevent duplicate processing
when the same courier sends the “same” location update multiple times (network retries, client re-sends, etc.).

**Endpoint**

- `POST /couriers/{courierId}/locations`

**Key format**

An idempotency key is derived from `courierId` and the request `time` using a **10-second bucket**:

- `key = courierId + ":" + floor(epochSecond/10)*10`

**HTTP behavior**

- **200 OK** → request is **processed** (service is called)
- **202 Accepted** → request is considered a **duplicate** (service is NOT called)

---

## E2E Testing with Postman

An end-to-end Postman collection is included in this repo.

**File**

- `postman/courier-tracking-e2e.postman_collection.json`

**How to run**

1. Start the application (Docker or IntelliJ).
2. Open Postman → **Import** → select the JSON file above.
3. In the imported collection, set the collection variable `baseUrl` if needed (default is `http://localhost:8080`).
4. Run the collection with the Postman Runner.

This collection covers:

- Idempotency (200 vs 202)
- Global validation errors (`VALIDATION_ERROR`)
- Business errors (`BUSINESS_ERROR`)
- Store entrance detection (within 100m)
- Re-entry window behavior (same store within `reentry.window` is ignored)

The application can be run either locally using run.sh for development convenience or inside a Docker container for a consistent and production-like environment.
