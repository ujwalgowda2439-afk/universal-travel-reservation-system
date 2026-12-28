# Universal Travel Reservation System (UTRS) — Database Architecture & Academic Documentation

## 1. System Architecture Overview

UTRS follows a **3-Tier Layered Architecture**:
1. **Presentation Layer (`com.utrs.ui`)**: Console-based interactive menu (`UTRSApplication`) for Passenger Management, Transport Systems, Trip Scheduling, Seat Availability, Travel Bookings, Search, and DBMS Concept Demonstrations.
2. **Business Logic & Data Access Layer (`com.utrs.service`, `com.utrs.dao`, `com.utrs.model`, `com.utrs.config`)**:
   - `DBConnection`: Centralized JDBC `Connection` factory reading `db.properties`.
   - DAOs (`PassengerDAO`, `TransportDAO`, `TripDAO`, `SeatDAO`, `BookingDAO`): Parameterized `PreparedStatement` and `CallableStatement` operations with explicit transaction boundaries (`COMMIT`, `ROLLBACK`, `SAVEPOINT`).
3. **Database Layer (MySQL 8.0)**:
   - 5 Core Normalized Tables (`passenger`, `transport_system`, `trip`, `seat`, `booking`) + 1 Trigger Audit Table (`booking_audit_log`).
   - Views, Stored Procedures, Triggers, Indexes, and Row-Level Locking (`SELECT ... FOR UPDATE`).

---

## 2. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    PASSENGER ||--o{ BOOKING : "makes"
    TRANSPORT_SYSTEM ||--o{ TRIP : "operates"
    TRANSPORT_SYSTEM ||--o{ SEAT : "contains"
    TRANSPORT_SYSTEM ||--o{ BOOKING : "assigned_to"
    TRIP ||--o{ BOOKING : "has"
    SEAT ||--o{ BOOKING : "reserved_in"

    PASSENGER {
        int passenger_id PK
        varchar full_name
        varchar email UK
        varchar phone UK
        enum gender
        date date_of_birth
        enum id_proof_type
        varchar id_proof_number UK
        varchar address
        timestamp created_at
    }

    TRANSPORT_SYSTEM {
        int transport_id PK
        varchar transport_code UK
        varchar transport_name
        enum transport_type
        varchar operator_name
        int total_capacity
        enum status
    }

    TRIP {
        int trip_id PK
        int transport_id FK
        varchar trip_code UK
        varchar origin
        varchar destination
        datetime departure_time
        datetime arrival_time
        decimal base_fare
        enum trip_status
    }

    SEAT {
        int seat_id PK
        int transport_id FK
        varchar seat_number
        enum travel_class
        enum seat_type
        decimal fare_multiplier
        boolean is_active
    }

    BOOKING {
        int booking_id PK
        varchar booking_reference UK
        int passenger_id FK
        int trip_id FK
        int transport_id FK
        int seat_id FK
        enum travel_class
        enum food_preference
        decimal total_fare
        enum booking_status
        timestamp booked_at
    }
```

### Cardinality Summary
- `passenger` (1) ──< (M) `booking`: A passenger can have zero or more bookings; each booking belongs to one passenger.
- `transport_system` (1) ──< (M) `trip`: A transport vehicle/carrier operates many scheduled trips; each trip uses one transport system.
- `transport_system` (1) ──< (M) `seat`: A transport system has many physical seats; each seat belongs to one transport system.
- `trip` (1) ──< (M) `booking`: A trip can have many bookings; each booking is for one trip.
- `seat` (1) ──< (M) `booking`: A seat can appear in multiple historical/cancelled bookings across trips, but only **one active** (`CONFIRMED` or `PENDING`) booking per `(trip_id, seat_id)`.

---

## 3. Functional Dependencies & Normalization (1NF to BCNF)

### 3.1 Functional Dependencies (FDs)
- **`passenger`**:
  - `passenger_id → {full_name, email, phone, gender, date_of_birth, id_proof_type, id_proof_number, address, created_at}`
  - Candidate keys: `passenger_id`, `email`, `phone`, `id_proof_number`.
- **`transport_system`**:
  - `transport_id → {transport_code, transport_name, transport_type, operator_name, total_capacity, status}`
  - Candidate keys: `transport_id`, `transport_code`.
- **`trip`**:
  - `trip_id → {transport_id, trip_code, origin, destination, departure_time, arrival_time, base_fare, trip_status}`
  - Candidate keys: `trip_id`, `trip_code`.
- **`seat`**:
  - `seat_id → {transport_id, seat_number, travel_class, seat_type, fare_multiplier, is_active}`
  - `(transport_id, seat_number) → {seat_id, travel_class, seat_type, fare_multiplier, is_active}`
- **`booking`**:
  - `booking_id → {booking_reference, passenger_id, trip_id, transport_id, seat_id, travel_class, food_preference, total_fare, booking_status, booked_at}`
  - Candidate keys: `booking_id`, `booking_reference`.

### 3.2 Normalization Verification
- **1NF**: All attributes are atomic (single-valued); no repeating groups or multi-valued columns (e.g., seats are rows in `seat`, not comma-separated strings).
- **2NF**: Every non-key attribute is fully functionally dependent on the entire primary key (all tables use single-attribute surrogate PKs, and composite candidate key `(transport_id, seat_number)` in `seat` determines all non-key attributes).
- **3NF**: No transitive dependencies exist among non-key attributes:
  - `passenger` details are not duplicated in `booking`.
  - `origin`, `destination`, `base_fare` are stored only in `trip`, not in `booking`.
  - `operator_name` and `transport_type` are stored only in `transport_system`, not in `trip`.
- **BCNF**: For every non-trivial functional dependency `X → Y`, `X` is a superkey in its respective relation.
  - Note: `booking.transport_id` is stored alongside `trip_id` and `seat_id` to satisfy the explicit project requirement that `booking` directly connects `passenger`, `trip`, `transport_system`, and `seat` via foreign keys, enforced to match `trip.transport_id` and `seat.transport_id` by database trigger `trg_booking_validate_insert`.
