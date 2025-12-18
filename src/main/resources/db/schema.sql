-- Flight Search System Database Schema
-- MySQL 8.0 compatible
-- Supports daily partitioning on schedules table

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS flight_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE flight_db;

-- ==================== Airports Table ====================
CREATE TABLE IF NOT EXISTS airports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    identifier VARCHAR(10) NOT NULL UNIQUE COMMENT 'Airport IATA/ICAO code',
    name VARCHAR(200) NOT NULL COMMENT 'Airport full name',
    city VARCHAR(100) NOT NULL COMMENT 'City name',
    country VARCHAR(100) NOT NULL COMMENT 'Country name',
    latitude DECIMAL(10, 7) COMMENT 'Latitude coordinate',
    longitude DECIMAL(10, 7) COMMENT 'Longitude coordinate',
    timezone VARCHAR(50) COMMENT 'Timezone (e.g., Asia/Kolkata)',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Whether airport is active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_airport_identifier (identifier),
    INDEX idx_airport_name (name),
    INDEX idx_airport_city (city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Airport master data';

-- ==================== Flights Table ====================
CREATE TABLE IF NOT EXISTS flights (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    identifier VARCHAR(20) NOT NULL UNIQUE COMMENT 'Flight identifier (e.g., 6E123)',
    airline_company VARCHAR(100) NOT NULL COMMENT 'Airline company name',
    provider VARCHAR(100) COMMENT 'Booking provider',
    series VARCHAR(50) COMMENT 'Flight series/type',
    aircraft_type VARCHAR(50) COMMENT 'Aircraft type/model',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Whether flight is active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_flight_identifier (identifier),
    INDEX idx_flight_airline (airline_company)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Flight master data';

-- ==================== Schedules Table ====================
-- Note: This table should be partitioned by departure_time on daily basis in production
-- For now, we create it without partitioning (partitioning requires specific MySQL setup)
CREATE TABLE IF NOT EXISTS schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    flight_id BIGINT NOT NULL COMMENT 'Reference to flights table',
    source_airport_id BIGINT NOT NULL COMMENT 'Reference to airports table',
    destination_airport_id BIGINT NOT NULL COMMENT 'Reference to airports table',
    departure_time DATETIME NOT NULL COMMENT 'Scheduled departure date and time',
    arrival_time DATETIME NOT NULL COMMENT 'Scheduled arrival date and time',
    frequency VARCHAR(20) NOT NULL COMMENT 'Schedule frequency: DAILY, WEEKLY, MONTHLY, YEARLY',
    base_price DECIMAL(10, 2) NOT NULL COMMENT 'Base price for this schedule',
    currency VARCHAR(3) DEFAULT 'INR' COMMENT 'Currency code',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Whether schedule is active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (flight_id) REFERENCES flights(id) ON DELETE RESTRICT,
    FOREIGN KEY (source_airport_id) REFERENCES airports(id) ON DELETE RESTRICT,
    FOREIGN KEY (destination_airport_id) REFERENCES airports(id) ON DELETE RESTRICT,
    UNIQUE KEY uk_schedule_flight_route_time (flight_id, source_airport_id, destination_airport_id, departure_time, arrival_time),
    INDEX idx_schedule_departure (departure_time),
    INDEX idx_schedule_arrival (arrival_time),
    INDEX idx_schedule_source_dest (source_airport_id, destination_airport_id),
    INDEX idx_schedule_flight (flight_id),
    INDEX idx_schedule_departure_date (departure_time, source_airport_id, destination_airport_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Flight schedules with specific dates and times';

-- ==================== Seats Table ====================
CREATE TABLE IF NOT EXISTS seats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    schedule_id BIGINT NOT NULL COMMENT 'Reference to schedules table',
    seat_class VARCHAR(20) NOT NULL COMMENT 'Seat class: ECONOMY, PREMIUM_ECONOMY, BUSINESS, FIRST',
    seat_identifier VARCHAR(10) NOT NULL COMMENT 'Seat identifier (e.g., 1A, 12B)',
    is_reserved BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Whether seat is reserved/booked',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (schedule_id) REFERENCES schedules(id) ON DELETE CASCADE,
    UNIQUE KEY uk_seat_schedule_identifier (schedule_id, seat_identifier),
    INDEX idx_seat_schedule (schedule_id),
    INDEX idx_seat_class (seat_class),
    INDEX idx_seat_reserved (is_reserved),
    INDEX idx_seat_schedule_class (schedule_id, seat_class, is_reserved)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Seat inventory for each schedule';

