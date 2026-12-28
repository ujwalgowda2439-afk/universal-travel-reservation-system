-- ============================================================================
-- Universal Travel Reservation System (UTRS)
-- File: 04_dbms_concepts_demo.sql
-- Purpose: Academic DBMS Demonstrations (Joins, Subqueries, Aggregates,
--          Transactions, Savepoints, Locking, and Query Optimization)
-- ============================================================================

USE utrs_db;

-- ============================================================================
-- 1. SQL JOINS (INNER, LEFT, RIGHT, SELF JOIN)
-- ============================================================================

-- 1a. INNER JOIN: All confirmed bookings with passenger, trip, and seat info
SELECT b.booking_reference, p.full_name, t.trip_code, t.origin, t.destination,
       ts.transport_type, s.seat_number, b.travel_class, b.food_preference, b.total_fare
FROM booking b
INNER JOIN passenger p         ON b.passenger_id = p.passenger_id
INNER JOIN trip t              ON b.trip_id = t.trip_id
INNER JOIN transport_system ts ON b.transport_id = ts.transport_id
INNER JOIN seat s              ON b.seat_id = s.seat_id
WHERE b.booking_status = 'CONFIRMED';

-- 1b. LEFT JOIN: List all passengers including those with zero bookings
SELECT p.passenger_id, p.full_name, p.email, COUNT(b.booking_id) AS total_bookings
FROM passenger p
LEFT JOIN booking b ON p.passenger_id = b.passenger_id
GROUP BY p.passenger_id, p.full_name, p.email;

-- 1c. RIGHT JOIN: List all seats on Flight FL-101 and any bookings on Trip 1
SELECT s.seat_number, s.travel_class, s.seat_type, b.booking_reference, b.booking_status
FROM booking b
RIGHT JOIN seat s ON b.seat_id = s.seat_id AND b.trip_id = 1
WHERE s.transport_id = 1;

-- 1d. SELF JOIN: Find pairs of trips departing from the same origin city
SELECT t1.trip_code AS trip_1, t2.trip_code AS trip_2, t1.origin,
       t1.destination AS dest_1, t2.destination AS dest_2
FROM trip t1
INNER JOIN trip t2 ON t1.origin = t2.origin AND t1.trip_id < t2.trip_id;

-- ============================================================================
-- 2. NESTED & CORRELATED SUBQUERIES
-- ============================================================================

-- 2a. Non-correlated subquery: Passengers who spent above average booking fare
SELECT full_name, email
FROM passenger
WHERE passenger_id IN (
    SELECT passenger_id
    FROM booking
    WHERE booking_status = 'CONFIRMED'
      AND total_fare > (SELECT AVG(total_fare) FROM booking WHERE booking_status = 'CONFIRMED')
);

-- 2b. Correlated subquery: Trips that have at least one confirmed booking
SELECT t.trip_code, t.origin, t.destination, t.base_fare
FROM trip t
WHERE EXISTS (
    SELECT 1 FROM booking b
    WHERE b.trip_id = t.trip_id AND b.booking_status = 'CONFIRMED'
);

-- ============================================================================
-- 3. AGGREGATE FUNCTIONS & GROUP BY / HAVING
-- ============================================================================

-- Revenue and booking count grouped by transport type, filtered by HAVING
SELECT ts.transport_type,
       COUNT(b.booking_id) AS confirmed_count,
       SUM(b.total_fare)   AS total_revenue,
       AVG(b.total_fare)   AS avg_fare,
       MAX(b.total_fare)   AS max_fare,
       MIN(b.total_fare)   AS min_fare
FROM booking b
INNER JOIN transport_system ts ON b.transport_id = ts.transport_id
WHERE b.booking_status = 'CONFIRMED'
GROUP BY ts.transport_type
HAVING SUM(b.total_fare) > 1000.00;

-- ============================================================================
-- 4. TRANSACTIONS: COMMIT, SAVEPOINT, ROLLBACK
-- ============================================================================

START TRANSACTION;

INSERT INTO passenger (full_name, email, phone, gender, date_of_birth, id_proof_type, id_proof_number, address)
VALUES ('Temp Test User', 'temp.user@example.com', '9999900001', 'OTHER', '2000-01-01', 'NATIONAL_ID', 'NID-TEMP-01', 'Test City');

SAVEPOINT sp_after_passenger;

-- Simulated erroneous update
UPDATE trip SET base_fare = base_fare + 500 WHERE trip_id = 1;

-- Rollback only to the savepoint (keeps passenger insert, undoes fare change)
ROLLBACK TO SAVEPOINT sp_after_passenger;

-- Rollback entire transaction so sample DB stays clean
ROLLBACK;

-- ============================================================================
-- 5. CONCURRENCY CONTROL & LOCKING
-- ============================================================================

-- Row-level pessimistic lock example (prevents lost updates / double booking)
SET SESSION TRANSACTION ISOLATION LEVEL REPEATABLE READ;
START TRANSACTION;
SELECT * FROM seat WHERE transport_id = 1 AND seat_number = '3B' FOR UPDATE;
-- Perform booking safely while row lock is held...
COMMIT;

-- ============================================================================
-- 6. INDEXING & QUERY OPTIMIZATION (EXPLAIN)
-- ============================================================================

EXPLAIN SELECT * FROM trip
WHERE origin = 'Bengaluru' AND destination = 'New Delhi' AND departure_time >= '2027-01-01';

EXPLAIN SELECT * FROM vw_booking_details WHERE passenger_name LIKE 'Aarav%';
