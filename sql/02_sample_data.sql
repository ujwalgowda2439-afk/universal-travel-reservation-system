-- ============================================================================
-- Universal Travel Reservation System (UTRS)
-- File: 02_sample_data.sql
-- Purpose: Populate realistic sample records for testing & demonstration
-- ============================================================================

USE utrs_db;

-- 1. Insert Passengers
INSERT INTO passenger (full_name, email, phone, gender, date_of_birth, id_proof_type, id_proof_number, address) VALUES
('Aarav Sharma',    'aarav.sharma@example.com',    '9876543210', 'MALE',   '1998-05-14', 'AADHAAR',         'AAD-1122-3344', '42 MG Road, Bengaluru'),
('Priya Nair',      'priya.nair@example.com',      '9876543211', 'FEMALE', '1999-11-22', 'PASSPORT',        'P8845123',      '15 Marine Drive, Kochi'),
('Rohan Deshmukh',  'rohan.d@example.com',         '9876543212', 'MALE',   '1995-03-08', 'DRIVING_LICENSE', 'MH12-20180045', '8 FC Road, Pune'),
('Ananya Verma',    'ananya.verma@example.com',    '9876543213', 'FEMALE', '2001-07-19', 'NATIONAL_ID',     'NID-778899',    '21 Park Street, Kolkata'),
('Vikram Malhotra', 'vikram.m@example.com',        '9876543214', 'MALE',   '1990-01-30', 'PASSPORT',        'Z9912345',      '102 Connaught Place, New Delhi'),
('Sneha Iyer',      'sneha.iyer@example.com',      '9876543215', 'FEMALE', '1997-09-11', 'AADHAAR',         'AAD-5566-7788', '77 Anna Salai, Chennai');

-- 2. Insert Transportation Systems
INSERT INTO transport_system (transport_code, transport_name, transport_type, operator_name, total_capacity, status) VALUES
('FL-101', 'SkyJet Boeing 737',        'FLIGHT', 'SkyJet Airways',       10, 'ACTIVE'),
('TR-204', 'Vande Bharat Express 204', 'TRAIN',  'Indian Railways',      10, 'ACTIVE'),
('BS-309', 'Volvo 9600 Sleeper',       'BUS',    'GreenLine Travels',     8, 'ACTIVE'),
('FR-401', 'Arabian Sea Catamaran',    'FERRY',  'Coastal Ferries Ltd',   6, 'ACTIVE');

-- 3. Insert Trips (Schedules & Fares)
INSERT INTO trip (transport_id, trip_code, origin, destination, departure_time, arrival_time, base_fare, trip_status) VALUES
(1, 'SJ-BLR-DEL-01', 'Bengaluru', 'New Delhi', '2027-01-15 06:30:00', '2027-01-15 09:15:00', 4500.00, 'SCHEDULED'),
(1, 'SJ-DEL-BOM-02', 'New Delhi', 'Mumbai',    '2027-01-16 14:00:00', '2027-01-16 16:10:00', 4200.00, 'SCHEDULED'),
(2, 'VB-MAS-BLR-01', 'Chennai',   'Bengaluru', '2027-01-15 05:50:00', '2027-01-15 10:15:00', 1100.00, 'SCHEDULED'),
(3, 'GL-PUN-GOA-01', 'Pune',      'Goa',       '2027-01-17 21:00:00', '2027-01-18 07:30:00',  950.00, 'SCHEDULED'),
(4, 'CF-BOM-GOA-01', 'Mumbai',    'Goa',       '2027-01-18 08:00:00', '2027-01-18 14:30:00', 1800.00, 'SCHEDULED');

-- 4. Insert Seats for each Transport System
-- Flight FL-101 (transport_id = 1)
INSERT INTO seat (transport_id, seat_number, travel_class, seat_type, fare_multiplier) VALUES
(1, '1A', 'BUSINESS',        'WINDOW', 2.20),
(1, '1B', 'BUSINESS',        'AISLE',  2.10),
(1, '2A', 'PREMIUM_ECONOMY', 'WINDOW', 1.40),
(1, '2B', 'PREMIUM_ECONOMY', 'AISLE',  1.35),
(1, '3A', 'ECONOMY',         'WINDOW', 1.05),
(1, '3B', 'ECONOMY',         'MIDDLE', 1.00),
(1, '3C', 'ECONOMY',         'AISLE',  1.00),
(1, '4A', 'ECONOMY',         'WINDOW', 1.05);

-- Train TR-204 (transport_id = 2)
INSERT INTO seat (transport_id, seat_number, travel_class, seat_type, fare_multiplier) VALUES
(2, 'EC-1', 'FIRST_CLASS', 'WINDOW', 1.80),
(2, 'EC-2', 'FIRST_CLASS', 'AISLE',  1.75),
(2, 'CC-1', 'ECONOMY',     'WINDOW', 1.00),
(2, 'CC-2', 'ECONOMY',     'MIDDLE', 1.00),
(2, 'CC-3', 'ECONOMY',     'AISLE',  1.00),
(2, 'CC-4', 'ECONOMY',     'WINDOW', 1.00);

-- Bus BS-309 (transport_id = 3)
INSERT INTO seat (transport_id, seat_number, travel_class, seat_type, fare_multiplier) VALUES
(3, 'L1', 'SLEEPER', 'BERTH_LOWER', 1.25),
(3, 'U1', 'SLEEPER', 'BERTH_UPPER', 1.10),
(3, 'S1', 'ECONOMY', 'WINDOW',      1.00),
(3, 'S2', 'ECONOMY', 'AISLE',       1.00);

-- Ferry FR-401 (transport_id = 4)
INSERT INTO seat (transport_id, seat_number, travel_class, seat_type, fare_multiplier) VALUES
(4, 'VIP-1', 'FIRST_CLASS', 'WINDOW', 1.75),
(4, 'VIP-2', 'BUSINESS',    'AISLE',  1.45),
(4, 'DK-1',  'ECONOMY',     'WINDOW', 1.00),
(4, 'DK-2',  'ECONOMY',     'AISLE',  1.00);

-- 5. Insert Sample Bookings
INSERT INTO booking (booking_reference, passenger_id, trip_id, transport_id, seat_id, travel_class, food_preference, total_fare, booking_status) VALUES
('UTRS-2027-0001', 1, 1, 1, 1,  'BUSINESS',        'VEG',         9900.00, 'CONFIRMED'),
('UTRS-2027-0002', 2, 1, 1, 5,  'ECONOMY',         'NON_VEG',     4725.00, 'CONFIRMED'),
('UTRS-2027-0003', 3, 3, 2, 9,  'FIRST_CLASS',     'JAIN',        1980.00, 'CONFIRMED'),
('UTRS-2027-0004', 4, 4, 3, 15, 'SLEEPER',         'VEGAN',       1187.50, 'CONFIRMED'),
('UTRS-2027-0005', 5, 2, 1, 3,  'PREMIUM_ECONOMY', 'GLUTEN_FREE', 5880.00, 'CONFIRMED'),
('UTRS-2027-0006', 6, 5, 4, 19, 'FIRST_CLASS',     'VEG',         3150.00, 'CANCELLED');
