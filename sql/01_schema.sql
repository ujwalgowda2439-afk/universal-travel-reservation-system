-- ============================================================================
-- Universal Travel Reservation System (UTRS)
-- File: 01_schema.sql
-- Purpose: DDL Script to create database, tables, constraints, and indexes
-- ============================================================================

DROP DATABASE IF EXISTS utrs_db;
CREATE DATABASE utrs_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE utrs_db;

-- ----------------------------------------------------------------------------
-- 1. PASSENGER TABLE
-- Stores passenger personal details and government ID verification
-- ----------------------------------------------------------------------------
CREATE TABLE passenger (
    passenger_id    INT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(120) NOT NULL UNIQUE,
    phone           VARCHAR(20)  NOT NULL UNIQUE,
    gender          ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL,
    date_of_birth   DATE         NOT NULL,
    id_proof_type   ENUM('PASSPORT', 'NATIONAL_ID', 'DRIVING_LICENSE', 'AADHAAR') NOT NULL,
    id_proof_number VARCHAR(40)  NOT NULL UNIQUE,
    address         VARCHAR(255),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_passenger_email CHECK (email LIKE '%@%.%'),
    CONSTRAINT chk_passenger_phone CHECK (CHAR_LENGTH(phone) >= 7)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. TRANSPORT_SYSTEM TABLE
-- Stores transportation vehicles/carriers (Flight, Train, Bus, Ferry)
-- ----------------------------------------------------------------------------
CREATE TABLE transport_system (
    transport_id    INT AUTO_INCREMENT PRIMARY KEY,
    transport_code  VARCHAR(20)  NOT NULL UNIQUE,
    transport_name  VARCHAR(100) NOT NULL,
    transport_type  ENUM('FLIGHT', 'TRAIN', 'BUS', 'FERRY') NOT NULL,
    operator_name   VARCHAR(100) NOT NULL,
    total_capacity  INT          NOT NULL,
    status          ENUM('ACTIVE', 'MAINTENANCE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_transport_capacity CHECK (total_capacity > 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. TRIP TABLE
-- Stores trip schedules, routes, and base fares
-- ----------------------------------------------------------------------------
CREATE TABLE trip (
    trip_id         INT AUTO_INCREMENT PRIMARY KEY,
    transport_id    INT           NOT NULL,
    trip_code       VARCHAR(25)   NOT NULL UNIQUE,
    origin          VARCHAR(80)   NOT NULL,
    destination     VARCHAR(80)   NOT NULL,
    departure_time  DATETIME      NOT NULL,
    arrival_time    DATETIME      NOT NULL,
    base_fare       DECIMAL(10,2) NOT NULL,
    trip_status     ENUM('SCHEDULED', 'BOARDING', 'DEPARTED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT fk_trip_transport
        FOREIGN KEY (transport_id) REFERENCES transport_system(transport_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_trip_times CHECK (arrival_time > departure_time),
    CONSTRAINT chk_trip_route CHECK (origin <> destination),
    CONSTRAINT chk_trip_fare  CHECK (base_fare > 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. SEAT TABLE
-- Stores physical seat numbers, classes, and categories per transport system
-- ----------------------------------------------------------------------------
CREATE TABLE seat (
    seat_id         INT AUTO_INCREMENT PRIMARY KEY,
    transport_id    INT          NOT NULL,
    seat_number     VARCHAR(10)  NOT NULL,
    travel_class    ENUM('ECONOMY', 'PREMIUM_ECONOMY', 'BUSINESS', 'FIRST_CLASS', 'SLEEPER') NOT NULL,
    seat_type       ENUM('WINDOW', 'AISLE', 'MIDDLE', 'BERTH_LOWER', 'BERTH_UPPER') NOT NULL,
    fare_multiplier DECIMAL(4,2) NOT NULL DEFAULT 1.00,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_seat_transport
        FOREIGN KEY (transport_id) REFERENCES transport_system(transport_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT uq_transport_seat UNIQUE (transport_id, seat_number),
    CONSTRAINT chk_seat_multiplier CHECK (fare_multiplier >= 1.00)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. BOOKING TABLE
-- Connects passenger, trip, transport_system, and seat with preferences
-- ----------------------------------------------------------------------------
CREATE TABLE booking (
    booking_id        INT AUTO_INCREMENT PRIMARY KEY,
    booking_reference VARCHAR(20)   NOT NULL UNIQUE,
    passenger_id      INT           NOT NULL,
    trip_id           INT           NOT NULL,
    transport_id      INT           NOT NULL,
    seat_id           INT           NOT NULL,
    travel_class      ENUM('ECONOMY', 'PREMIUM_ECONOMY', 'BUSINESS', 'FIRST_CLASS', 'SLEEPER') NOT NULL,
    food_preference   ENUM('NONE', 'VEG', 'NON_VEG', 'VEGAN', 'JAIN', 'GLUTEN_FREE') NOT NULL DEFAULT 'NONE',
    total_fare        DECIMAL(10,2) NOT NULL,
    booking_status    ENUM('CONFIRMED', 'CANCELLED', 'PENDING', 'WAITLISTED') NOT NULL DEFAULT 'CONFIRMED',
    booked_at         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- Generated column ensures a seat on a trip cannot have two active bookings
    active_seat_key   VARCHAR(40) GENERATED ALWAYS AS (
        CASE
            WHEN booking_status IN ('CONFIRMED', 'PENDING')
            THEN CONCAT(trip_id, '-', seat_id)
            ELSE NULL
        END
    ) STORED,
    CONSTRAINT uq_active_trip_seat UNIQUE (active_seat_key),
    CONSTRAINT fk_booking_passenger
        FOREIGN KEY (passenger_id) REFERENCES passenger(passenger_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_booking_trip
        FOREIGN KEY (trip_id) REFERENCES trip(trip_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_booking_transport
        FOREIGN KEY (transport_id) REFERENCES transport_system(transport_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_booking_seat
        FOREIGN KEY (seat_id) REFERENCES seat(seat_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_booking_fare CHECK (total_fare >= 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. BOOKING_AUDIT_LOG TABLE (Supporting table for Triggers & Auditing)
-- ----------------------------------------------------------------------------
CREATE TABLE booking_audit_log (
    audit_id          INT AUTO_INCREMENT PRIMARY KEY,
    booking_id        INT         NOT NULL,
    booking_reference VARCHAR(20) NOT NULL,
    action_type       ENUM('INSERT', 'UPDATE', 'CANCEL') NOT NULL,
    old_status        VARCHAR(20),
    new_status        VARCHAR(20),
    action_timestamp  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remarks           VARCHAR(255)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- INDEXES FOR QUERY OPTIMIZATION
-- ----------------------------------------------------------------------------
CREATE INDEX idx_passenger_name      ON passenger(full_name);
CREATE INDEX idx_trip_route_date     ON trip(origin, destination, departure_time);
CREATE INDEX idx_trip_status         ON trip(trip_status);
CREATE INDEX idx_seat_class_active   ON seat(transport_id, travel_class, is_active);
CREATE INDEX idx_booking_passenger   ON booking(passenger_id);
CREATE INDEX idx_booking_trip_status ON booking(trip_id, booking_status);
