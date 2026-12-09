-- ============================================================
-- Smart Parking Management System
-- Database setup and sample data
-- Database: smart_parking_db
-- MySQL version: 8.4.11 (or compatible MySQL 8.x)
--
-- IMPORTANT:
--   1. This script is intended for a NEW / EMPTY database.
--   2. It does NOT drop or delete an existing database.
--   3. If smart_parking_db already contains these tables, do not
--      run this script over that database. Back up first or use
--      a separate empty database.
--   4. Sample passwords and payment transactions are placeholders
--      for development/testing only.
-- ============================================================

CREATE DATABASE IF NOT EXISTS smart_parking_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE smart_parking_db;

-- ============================================================
-- 1. USERS
-- Roles allowed: ADMIN, CUSTOMER
-- ============================================================

CREATE TABLE users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(15) DEFAULT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (user_id),
    UNIQUE KEY email (email),
    UNIQUE KEY phone (phone),

    CONSTRAINT chk_users_role
        CHECK (role IN ('ADMIN', 'CUSTOMER'))
) ENGINE=InnoDB;

-- ============================================================
-- 2. VEHICLES
-- A vehicle belongs to one user.
-- uq_vehicle_owner supports the composite booking foreign key.
-- ============================================================

CREATE TABLE vehicles (
    vehicle_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    vehicle_number VARCHAR(20) NOT NULL,
    vehicle_type VARCHAR(30) NOT NULL,
    vehicle_name VARCHAR(50) DEFAULT NULL,

    PRIMARY KEY (vehicle_id),
    UNIQUE KEY vehicle_number (vehicle_number),
    UNIQUE KEY uq_vehicle_owner (user_id, vehicle_id),
    KEY user_id (user_id),

    CONSTRAINT vehicles_ibfk_1
        FOREIGN KEY (user_id) REFERENCES users (user_id),

    CONSTRAINT chk_vehicles_type
        CHECK (vehicle_type IN ('CAR', 'BIKE'))
) ENGINE=InnoDB;

-- ============================================================
-- 3. PARKING LOCATIONS
-- Use parking_locations (not parking_lots) consistently.
-- ============================================================

CREATE TABLE parking_locations (
    location_id BIGINT NOT NULL AUTO_INCREMENT,
    location_name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    latitude DECIMAL(10,7) DEFAULT NULL,
    longitude DECIMAL(10,7) DEFAULT NULL,
    hourly_rate DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_by BIGINT DEFAULT NULL,

    PRIMARY KEY (location_id),
    KEY fk_location_admin (created_by),

    CONSTRAINT fk_location_admin
        FOREIGN KEY (created_by) REFERENCES users (user_id),

    CONSTRAINT chk_parking_locations_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
) ENGINE=InnoDB;

-- ============================================================
-- 4. PARKING SLOTS
-- Slot numbers must be unique within each parking location.
-- Operational status is separate from time-based availability.
-- ============================================================

CREATE TABLE parking_slots (
    slot_id BIGINT NOT NULL AUTO_INCREMENT,
    location_id BIGINT NOT NULL,
    slot_number VARCHAR(20) NOT NULL,
    vehicle_type VARCHAR(30) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_by BIGINT DEFAULT NULL,

    PRIMARY KEY (slot_id),
    UNIQUE KEY location_id (location_id, slot_number),
    KEY fk_slot_admin (created_by),

    CONSTRAINT fk_slot_admin
        FOREIGN KEY (created_by) REFERENCES users (user_id),

    CONSTRAINT parking_slots_ibfk_1
        FOREIGN KEY (location_id) REFERENCES parking_locations (location_id),

    CONSTRAINT chk_parking_slots_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'MAINTENANCE')),

    CONSTRAINT chk_parking_slots_vehicle_type
        CHECK (vehicle_type IN ('CAR', 'BIKE'))
) ENGINE=InnoDB;

-- ============================================================
-- 5. BOOKINGS
-- Composite FK ensures the selected vehicle belongs to the
-- customer recorded on the booking.
-- idx_slot_time supports time-overlap availability queries.
-- ============================================================

CREATE TABLE bookings (
    booking_id BIGINT NOT NULL AUTO_INCREMENT,
    booking_code VARCHAR(50) NOT NULL,
    user_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(30) DEFAULT 'PENDING_PAYMENT',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (booking_id),
    UNIQUE KEY booking_code (booking_code),
    KEY vehicle_id (vehicle_id),
    KEY idx_slot_time (slot_id, start_time, end_time),

    CONSTRAINT bookings_ibfk_1
        FOREIGN KEY (user_id) REFERENCES users (user_id),

    CONSTRAINT bookings_ibfk_3
        FOREIGN KEY (slot_id) REFERENCES parking_slots (slot_id),

    CONSTRAINT fk_booking_vehicle_owner
        FOREIGN KEY (user_id, vehicle_id)
        REFERENCES vehicles (user_id, vehicle_id),

    CONSTRAINT bookings_chk_1
        CHECK (end_time > start_time),

    CONSTRAINT chk_bookings_status
        CHECK (
            status IN (
                'PENDING_PAYMENT',
                'CONFIRMED',
                'ACTIVE',
                'COMPLETED',
                'CANCELLED',
                'EXPIRED'
            )
        )
) ENGINE=InnoDB;

-- ============================================================
-- 6. PAYMENTS
-- Multiple payment attempts per booking are currently possible.
-- Do not store card numbers, CVVs, or UPI PINs here.
-- ============================================================

CREATE TABLE payments (
    payment_id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    transaction_id VARCHAR(100) DEFAULT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(30) DEFAULT NULL,
    payment_status VARCHAR(30) DEFAULT 'INITIATED',
    payment_date DATETIME DEFAULT NULL,

    PRIMARY KEY (payment_id),
    UNIQUE KEY transaction_id (transaction_id),
    KEY booking_id (booking_id),

    CONSTRAINT payments_ibfk_1
        FOREIGN KEY (booking_id) REFERENCES bookings (booking_id),

    CONSTRAINT chk_payments_status
        CHECK (payment_status IN ('INITIATED', 'SUCCESS', 'FAILED'))
) ENGINE=InnoDB;

-- ============================================================
-- 7. AUDIT LOGS
-- If a user is deleted, retain the log and set user_id to NULL.
-- ============================================================

CREATE TABLE audit_logs (
    audit_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT DEFAULT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50) DEFAULT NULL,
    entity_id BIGINT DEFAULT NULL,
    description TEXT,
    ip_address VARCHAR(45) DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (audit_id),
    KEY user_id (user_id),

    CONSTRAINT audit_logs_ibfk_1
        FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================
-- SAMPLE DATA
-- These records are for local development and testing only.
-- Password strings below are dummy placeholders, not usable
-- production BCrypt hashes.
-- ============================================================

-- 1. Users
INSERT INTO users
    (user_id, full_name, email, phone, password_hash, role)
VALUES
    (1, 'Rahul Patil', 'rahul@gmail.com', '9876543210',
     'dummy_hash_customer', 'CUSTOMER'),
    (2, 'Admin User', 'admin@gmail.com', '9876543211',
     'dummy_hash_admin', 'ADMIN');

-- 2. Vehicles
INSERT INTO vehicles
    (vehicle_id, user_id, vehicle_number, vehicle_type, vehicle_name)
VALUES
    (1, 1, 'MH12AB1234', 'CAR', 'Swift'),
    (2, 1, 'MH12CD5678', 'BIKE', 'Pulsar'),
    (3, 2, 'MH12EF9012', 'CAR', 'Honda City');

-- 3. Parking locations
-- Illustrative sample locations/coordinates for database practice.
INSERT INTO parking_locations
    (location_id, location_name, address, latitude, longitude,
     hourly_rate, status, created_by)
VALUES
    (1, 'Pune Central Parking', 'Shivajinagar, Pune, Maharashtra',
     18.5204300, 73.8567440, 30.00, 'ACTIVE', 2),
    (2, 'Deccan Parking', 'Deccan Gymkhana, Pune, Maharashtra',
     18.5167000, 73.8410000, 40.00, 'ACTIVE', 2),
    (3, 'Kothrud Parking', 'Kothrud, Pune, Maharashtra',
     18.5074000, 73.8077000, 25.00, 'ACTIVE', 2);

-- 4. Parking slots
INSERT INTO parking_slots
    (slot_id, location_id, slot_number, vehicle_type, status, created_by)
VALUES
    (1,  1, 'P1', 'CAR',  'ACTIVE', 2),
    (2,  1, 'P2', 'CAR',  'ACTIVE', 2),
    (3,  1, 'P3', 'BIKE', 'ACTIVE', 2),
    (4,  1, 'P4', 'BIKE', 'ACTIVE', 2),
    (5,  2, 'D1', 'CAR',  'ACTIVE', 2),
    (6,  2, 'D2', 'CAR',  'ACTIVE', 2),
    (7,  2, 'D3', 'BIKE', 'ACTIVE', 2),
    (8,  2, 'D4', 'BIKE', 'ACTIVE', 2),
    (9,  3, 'K1', 'CAR',  'ACTIVE', 2),
    (10, 3, 'K2', 'CAR',  'ACTIVE', 2),
    (11, 3, 'K3', 'BIKE', 'ACTIVE', 2),
    (12, 3, 'K4', 'BIKE', 'ACTIVE', 2);

-- 5. Bookings
-- Sample bookings use the development test date 2026-12-10.
INSERT INTO bookings
    (booking_id, booking_code, user_id, vehicle_id, slot_id,
     start_time, end_time, total_amount, status, created_at)
VALUES
    (1, 'SPB1001', 1, 1, 1,
     '2026-12-10 10:00:00', '2026-12-10 12:00:00',
     60.00, 'CONFIRMED', '2026-12-09 15:29:38'),
    (2, 'SPB1002', 1, 2, 5,
     '2026-12-10 11:00:00', '2026-12-10 13:00:00',
     80.00, 'CONFIRMED', '2026-12-09 15:29:38');

-- 6. Payments
-- These are dummy development records, not real transactions.
INSERT INTO payments
    (payment_id, booking_id, transaction_id, amount,
     payment_method, payment_status, payment_date)
VALUES
    (1, 1, 'TXN1001', 60.00, 'UPI',  'SUCCESS',
     '2026-12-10 09:55:00'),
    (2, 2, 'TXN1002', 80.00, 'CARD', 'SUCCESS',
     '2026-12-10 10:55:00');

-- 7. Audit logs
INSERT INTO audit_logs
    (audit_id, user_id, action, entity_type, entity_id,
     description, ip_address)
VALUES
    (1, 2, 'ADD_LOCATION', 'PARKING_LOCATION', 1,
     'Admin added Pune Central Parking', '192.168.1.10'),
    (2, 2, 'ADD_SLOT', 'PARKING_SLOT', 1,
     'Admin created parking slot P1', '192.168.1.10'),
    (3, 1, 'CREATE_BOOKING', 'BOOKING', 1,
     'Customer Rahul created booking SPB1001', '192.168.1.20'),
    (4, 1, 'PAYMENT_SUCCESS', 'PAYMENT', 1,
     'Payment TXN1001 completed successfully', '192.168.1.20');

-- ============================================================
-- VERIFICATION QUERIES
-- Run these after setup to confirm the imported sample data.
-- ============================================================

SHOW TABLES;

SELECT 'users' AS table_name, COUNT(*) AS record_count FROM users
UNION ALL
SELECT 'vehicles', COUNT(*) FROM vehicles
UNION ALL
SELECT 'parking_locations', COUNT(*) FROM parking_locations
UNION ALL
SELECT 'parking_slots', COUNT(*) FROM parking_slots
UNION ALL
SELECT 'bookings', COUNT(*) FROM bookings
UNION ALL
SELECT 'payments', COUNT(*) FROM payments
UNION ALL
SELECT 'audit_logs', COUNT(*) FROM audit_logs;

-- Verify that each booking's vehicle belongs to its booking user.
SELECT
    b.booking_code,
    u.full_name,
    v.vehicle_number,
    b.user_id AS booking_user_id,
    v.user_id AS vehicle_owner_id
FROM bookings b
JOIN users u ON u.user_id = b.user_id
JOIN vehicles v ON v.vehicle_id = b.vehicle_id;

-- Verify booking/payment amounts and statuses.
SELECT
    b.booking_code,
    b.total_amount AS booking_amount,
    p.amount AS payment_amount,
    p.payment_status
FROM bookings b
LEFT JOIN payments p ON p.booking_id = b.booking_id;

-- ============================================================
-- AVAILABILITY QUERY EXAMPLE
-- Operational slot status must be ACTIVE.
-- A slot is time-available if no CONFIRMED or ACTIVE booking
-- overlaps the requested interval.
--
-- Replace the slot ID and requested times as needed.
-- Overlap rule:
-- existing start < requested end
-- AND existing end > requested start
-- ============================================================

-- Example: check slot 1 for 2026-12-10 12:00 to 14:00.
SELECT
    ps.slot_id,
    ps.slot_number,
    CASE
        WHEN ps.status <> 'ACTIVE' THEN 'NOT OPERATIONAL'
        WHEN EXISTS (
            SELECT 1
            FROM bookings b
            WHERE b.slot_id = ps.slot_id
              AND b.status IN ('CONFIRMED', 'ACTIVE')
              AND b.start_time < '2026-12-10 14:00:00'
              AND b.end_time > '2026-12-10 12:00:00'
        ) THEN 'UNAVAILABLE'
        ELSE 'AVAILABLE'
    END AS availability
FROM parking_slots ps
WHERE ps.slot_id = 1;

-- End of Smart Parking database setup script.
