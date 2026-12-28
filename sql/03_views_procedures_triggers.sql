-- ============================================================================
-- Universal Travel Reservation System (UTRS)
-- File: 03_views_procedures_triggers.sql
-- Purpose: Views, Stored Procedures, and Triggers for UTRS
-- ============================================================================

USE utrs_db;

-- ============================================================================
-- PART 1: VIEWS
-- ============================================================================

-- View 1: Available Trips with Transport Details and Available Seat Count
CREATE OR REPLACE VIEW vw_available_trips AS
SELECT
    t.trip_id,
    t.trip_code,
    ts.transport_id,
    ts.transport_code,
    ts.transport_name,
    ts.transport_type,
    ts.operator_name,
    t.origin,
    t.destination,
    t.departure_time,
    t.arrival_time,
    t.base_fare,
    t.trip_status,
    (SELECT COUNT(*)
     FROM seat s
     WHERE s.transport_id = t.transport_id
       AND s.is_active = TRUE
       AND NOT EXISTS (
           SELECT 1 FROM booking b
           WHERE b.trip_id = t.trip_id
             AND b.seat_id = s.seat_id
             AND b.booking_status IN ('CONFIRMED', 'PENDING')
       )
    ) AS available_seats
FROM trip t
INNER JOIN transport_system ts ON t.transport_id = ts.transport_id
WHERE t.trip_status = 'SCHEDULED'
  AND ts.status = 'ACTIVE';

-- View 2: Full Booking Details (5-Table Join)
CREATE OR REPLACE VIEW vw_booking_details AS
SELECT
    b.booking_id,
    b.booking_reference,
    b.booking_status,
    b.booked_at,
    p.passenger_id,
    p.full_name AS passenger_name,
    p.email,
    p.phone,
    t.trip_id,
    t.trip_code,
    t.origin,
    t.destination,
    t.departure_time,
    t.arrival_time,
    ts.transport_id,
    ts.transport_code,
    ts.transport_name,
    ts.transport_type,
    s.seat_id,
    s.seat_number,
    b.travel_class,
    s.seat_type,
    b.food_preference,
    b.total_fare
FROM booking b
INNER JOIN passenger p        ON b.passenger_id = p.passenger_id
INNER JOIN trip t             ON b.trip_id = t.trip_id
INNER JOIN transport_system ts ON b.transport_id = ts.transport_id
INNER JOIN seat s             ON b.seat_id = s.seat_id;

-- View 3: Trip Revenue & Occupancy Summary (Aggregate View)
CREATE OR REPLACE VIEW vw_trip_revenue_summary AS
SELECT
    t.trip_id,
    t.trip_code,
    CONCAT(t.origin, ' -> ', t.destination) AS route,
    ts.transport_type,
    COUNT(CASE WHEN b.booking_status = 'CONFIRMED' THEN 1 END) AS confirmed_bookings,
    COUNT(CASE WHEN b.booking_status = 'CANCELLED' THEN 1 END) AS cancelled_bookings,
    COALESCE(SUM(CASE WHEN b.booking_status = 'CONFIRMED' THEN b.total_fare ELSE 0 END), 0.00) AS total_revenue
FROM trip t
INNER JOIN transport_system ts ON t.transport_id = ts.transport_id
LEFT JOIN booking b ON t.trip_id = b.trip_id
GROUP BY t.trip_id, t.trip_code, t.origin, t.destination, ts.transport_type;

-- ============================================================================
-- PART 2: TRIGGERS
-- ============================================================================

DELIMITER //

-- Trigger 1: Validate Booking Integrity Before Insert
DROP TRIGGER IF EXISTS trg_booking_validate_insert //
CREATE TRIGGER trg_booking_validate_insert
BEFORE INSERT ON booking
FOR EACH ROW
BEGIN
    DECLARE v_trip_transport_id INT;
    DECLARE v_seat_transport_id INT;
    DECLARE v_trip_status VARCHAR(20);
    DECLARE v_seat_active BOOLEAN;
    DECLARE v_base_fare DECIMAL(10,2);
    DECLARE v_multiplier DECIMAL(4,2);

    SELECT transport_id, trip_status, base_fare
    INTO v_trip_transport_id, v_trip_status, v_base_fare
    FROM trip
    WHERE trip_id = NEW.trip_id;

    IF v_trip_transport_id IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Invalid trip_id: Trip does not exist.';
    END IF;

    IF v_trip_status <> 'SCHEDULED' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Bookings are only allowed for SCHEDULED trips.';
    END IF;

    SELECT transport_id, is_active, fare_multiplier
    INTO v_seat_transport_id, v_seat_active, v_multiplier
    FROM seat
    WHERE seat_id = NEW.seat_id;

    IF v_seat_transport_id IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Invalid seat_id: Seat does not exist.';
    END IF;

    IF v_seat_active = FALSE THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Selected seat is inactive/under maintenance.';
    END IF;

    IF v_trip_transport_id <> NEW.transport_id OR v_seat_transport_id <> NEW.transport_id THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Referential mismatch: transport_id must match both trip and seat.';
    END IF;

    -- Auto-calculate fare if caller passed 0
    IF NEW.total_fare <= 0 THEN
        SET NEW.total_fare = ROUND(v_base_fare * v_multiplier, 2);
    END IF;
END //

-- Trigger 2: Audit Log After Booking Insert
DROP TRIGGER IF EXISTS trg_booking_audit_insert //
CREATE TRIGGER trg_booking_audit_insert
AFTER INSERT ON booking
FOR EACH ROW
BEGIN
    INSERT INTO booking_audit_log (booking_id, booking_reference, action_type, old_status, new_status, remarks)
    VALUES (NEW.booking_id, NEW.booking_reference, 'INSERT', NULL, NEW.booking_status,
            CONCAT('New booking created for passenger_id=', NEW.passenger_id, ', trip_id=', NEW.trip_id));
END //

-- Trigger 3: Audit Log After Booking Update / Cancellation
DROP TRIGGER IF EXISTS trg_booking_audit_update //
CREATE TRIGGER trg_booking_audit_update
AFTER UPDATE ON booking
FOR EACH ROW
BEGIN
    DECLARE v_action VARCHAR(10);
    IF OLD.booking_status <> 'CANCELLED' AND NEW.booking_status = 'CANCELLED' THEN
        SET v_action = 'CANCEL';
    ELSE
        SET v_action = 'UPDATE';
    END IF;

    INSERT INTO booking_audit_log (booking_id, booking_reference, action_type, old_status, new_status, remarks)
    VALUES (NEW.booking_id, NEW.booking_reference, v_action, OLD.booking_status, NEW.booking_status,
            CONCAT('Status changed from ', OLD.booking_status, ' to ', NEW.booking_status));
END //

-- ============================================================================
-- PART 3: STORED PROCEDURES
-- ============================================================================

-- Procedure 1: Create Booking with Row-Level Locking & Transaction Safety
DROP PROCEDURE IF EXISTS sp_create_booking //
CREATE PROCEDURE sp_create_booking(
    IN  p_passenger_id    INT,
    IN  p_trip_id         INT,
    IN  p_seat_id         INT,
    IN  p_food_preference VARCHAR(20),
    OUT p_booking_id      INT,
    OUT p_booking_ref     VARCHAR(20),
    OUT p_total_fare      DECIMAL(10,2)
)
BEGIN
    DECLARE v_transport_id INT;
    DECLARE v_base_fare DECIMAL(10,2);
    DECLARE v_travel_class VARCHAR(20);
    DECLARE v_multiplier DECIMAL(4,2);
    DECLARE v_existing_count INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    -- Lock trip row
    SELECT transport_id, base_fare
    INTO v_transport_id, v_base_fare
    FROM trip
    WHERE trip_id = p_trip_id AND trip_status = 'SCHEDULED'
    FOR UPDATE;

    IF v_transport_id IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Trip not found or not in SCHEDULED status.';
    END IF;

    -- Lock seat row
    SELECT travel_class, fare_multiplier
    INTO v_travel_class, v_multiplier
    FROM seat
    WHERE seat_id = p_seat_id AND transport_id = v_transport_id AND is_active = TRUE
    FOR UPDATE;

    IF v_travel_class IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Seat not available for this trip transport system.';
    END IF;

    -- Lock any active booking for this trip & seat
    SELECT COUNT(*)
    INTO v_existing_count
    FROM booking
    WHERE trip_id = p_trip_id
      AND seat_id = p_seat_id
      AND booking_status IN ('CONFIRMED', 'PENDING')
    FOR UPDATE;

    IF v_existing_count > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Seat is already booked for this trip.';
    END IF;

    SET p_total_fare = ROUND(v_base_fare * v_multiplier, 2);
    SET p_booking_ref = CONCAT('UTRS-', YEAR(CURDATE()), '-', LPAD(FLOOR(RAND() * 999999), 6, '0'));

    INSERT INTO booking (
        booking_reference, passenger_id, trip_id, transport_id, seat_id,
        travel_class, food_preference, total_fare, booking_status
    ) VALUES (
        p_booking_ref, p_passenger_id, p_trip_id, v_transport_id, p_seat_id,
        v_travel_class, p_food_preference, p_total_fare, 'CONFIRMED'
    );

    SET p_booking_id = LAST_INSERT_ID();
    COMMIT;
END //

-- Procedure 2: Cancel Booking
DROP PROCEDURE IF EXISTS sp_cancel_booking //
CREATE PROCEDURE sp_cancel_booking(IN p_booking_reference VARCHAR(20))
BEGIN
    DECLARE v_status VARCHAR(20);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT booking_status INTO v_status
    FROM booking
    WHERE booking_reference = p_booking_reference
    FOR UPDATE;

    IF v_status IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Booking reference not found.';
    END IF;

    IF v_status = 'CANCELLED' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Booking is already cancelled.';
    END IF;

    UPDATE booking
    SET booking_status = 'CANCELLED'
    WHERE booking_reference = p_booking_reference;

    COMMIT;
END //

-- Procedure 3: Search Bookings by Passenger Keyword (Name, Email, or Phone)
DROP PROCEDURE IF EXISTS sp_search_bookings_by_passenger //
CREATE PROCEDURE sp_search_bookings_by_passenger(IN p_keyword VARCHAR(100))
BEGIN
    SELECT *
    FROM vw_booking_details
    WHERE passenger_name LIKE CONCAT('%', p_keyword, '%')
       OR email          LIKE CONCAT('%', p_keyword, '%')
       OR phone          LIKE CONCAT('%', p_keyword, '%')
    ORDER BY booked_at DESC;
END //

DELIMITER ;
