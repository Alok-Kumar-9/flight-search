-- Sample Data for Flight Search System
-- Use this script to populate the database with test data

USE flight_db;

-- ==================== Sample Airports ====================
INSERT INTO airports (identifier, name, city, country, latitude, longitude, timezone, is_active) VALUES
('DEL', 'Indira Gandhi International Airport', 'New Delhi', 'India', 28.5562, 77.1000, 'Asia/Kolkata', TRUE),
('BOM', 'Chhatrapati Shivaji Maharaj International Airport', 'Mumbai', 'India', 19.0896, 72.8656, 'Asia/Kolkata', TRUE),
('BLR', 'Kempegowda International Airport', 'Bangalore', 'India', 13.1986, 77.7066, 'Asia/Kolkata', TRUE),
('CCU', 'Netaji Subhas Chandra Bose International Airport', 'Kolkata', 'India', 22.6547, 88.4467, 'Asia/Kolkata', TRUE),
('MAA', 'Chennai International Airport', 'Chennai', 'India', 12.9944, 80.1806, 'Asia/Kolkata', TRUE),
('HYD', 'Rajiv Gandhi International Airport', 'Hyderabad', 'India', 17.2403, 78.4294, 'Asia/Kolkata', TRUE),
('PAT', 'Jay Prakash Narayan Airport', 'Patna', 'India', 25.5913, 85.0880, 'Asia/Kolkata', TRUE),
('PNQ', 'Pune Airport', 'Pune', 'India', 18.5822, 73.9197, 'Asia/Kolkata', TRUE);

-- ==================== Sample Flights ====================
INSERT INTO flights (identifier, airline_company, provider, series, aircraft_type, is_active) VALUES
('6E123', 'IndiGo', 'Direct', 'Domestic', 'A320', TRUE),
('6E456', 'IndiGo', 'Direct', 'Domestic', 'A320', TRUE),
('AI789', 'Air India', 'Direct', 'Domestic', 'Boeing 787', TRUE),
('SG234', 'SpiceJet', 'Direct', 'Domestic', 'Boeing 737', TRUE),
('G8123', 'GoAir', 'Direct', 'Domestic', 'A320', TRUE),
('AI456', 'Air India', 'Direct', 'Domestic', 'A320', TRUE);

-- ==================== Sample Schedules ====================
-- Note: These are example schedules. In production, schedules are generated automatically
-- for the next 6 months when created via API.

-- Sample schedule: DEL -> BOM (IndiGo 6E123)
INSERT INTO schedules (flight_id, source_airport_id, destination_airport_id, departure_time, arrival_time, frequency, base_price, currency, is_active) VALUES
(1, 1, 2, '2025-01-15 08:00:00', '2025-01-15 10:30:00', 'DAILY', 3500.00, 'INR', TRUE),
(1, 1, 2, '2025-01-15 14:00:00', '2025-01-15 16:30:00', 'DAILY', 4000.00, 'INR', TRUE);

-- Sample schedule: BOM -> BLR (IndiGo 6E456)
INSERT INTO schedules (flight_id, source_airport_id, destination_airport_id, departure_time, arrival_time, frequency, base_price, currency, is_active) VALUES
(2, 2, 3, '2025-01-15 11:00:00', '2025-01-15 12:30:00', 'DAILY', 3000.00, 'INR', TRUE),
(2, 2, 3, '2025-01-15 18:00:00', '2025-01-15 19:30:00', 'DAILY', 3200.00, 'INR', TRUE);

-- Sample schedule: DEL -> BLR (Air India AI789) - Direct
INSERT INTO schedules (flight_id, source_airport_id, destination_airport_id, departure_time, arrival_time, frequency, base_price, currency, is_active) VALUES
(3, 1, 3, '2025-01-15 09:00:00', '2025-01-15 11:30:00', 'DAILY', 4500.00, 'INR', TRUE);

-- Sample schedule: PAT -> CCU (SpiceJet SG234)
INSERT INTO schedules (flight_id, source_airport_id, destination_airport_id, departure_time, arrival_time, frequency, base_price, currency, is_active) VALUES
(4, 7, 4, '2025-01-15 18:00:00', '2025-01-15 20:00:00', 'DAILY', 4000.00, 'INR', TRUE);

-- Sample schedule: CCU -> BLR (GoAir G8123)
INSERT INTO schedules (flight_id, source_airport_id, destination_airport_id, departure_time, arrival_time, frequency, base_price, currency, is_active) VALUES
(5, 4, 3, '2025-01-15 20:30:00', '2025-01-15 22:00:00', 'DAILY', 3500.00, 'INR', TRUE);

-- ==================== Sample Seats ====================
-- Generate seats for each schedule
-- For schedule ID 1 (DEL -> BOM, 08:00)
INSERT INTO seats (schedule_id, seat_class, seat_identifier, is_reserved) VALUES
(1, 'ECONOMY', '1A', FALSE), (1, 'ECONOMY', '1B', FALSE), (1, 'ECONOMY', '1C', FALSE),
(1, 'ECONOMY', '2A', FALSE), (1, 'ECONOMY', '2B', FALSE), (1, 'ECONOMY', '2C', FALSE),
(1, 'BUSINESS', '10A', FALSE), (1, 'BUSINESS', '10B', FALSE), (1, 'BUSINESS', '10C', FALSE);

-- For schedule ID 2 (BOM -> BLR, 11:00)
INSERT INTO seats (schedule_id, seat_class, seat_identifier, is_reserved) VALUES
(2, 'ECONOMY', '1A', FALSE), (2, 'ECONOMY', '1B', FALSE), (2, 'ECONOMY', '1C', FALSE),
(2, 'ECONOMY', '2A', FALSE), (2, 'ECONOMY', '2B', FALSE), (2, 'ECONOMY', '2C', FALSE),
(2, 'BUSINESS', '10A', FALSE), (2, 'BUSINESS', '10B', FALSE), (2, 'BUSINESS', '10C', FALSE);

-- For schedule ID 3 (DEL -> BLR, 09:00)
INSERT INTO seats (schedule_id, seat_class, seat_identifier, is_reserved) VALUES
(3, 'ECONOMY', '1A', FALSE), (3, 'ECONOMY', '1B', FALSE), (3, 'ECONOMY', '1C', FALSE),
(3, 'ECONOMY', '2A', FALSE), (3, 'ECONOMY', '2B', FALSE), (3, 'ECONOMY', '2C', FALSE),
(3, 'BUSINESS', '10A', FALSE), (3, 'BUSINESS', '10B', FALSE), (3, 'BUSINESS', '10C', FALSE);

-- For schedule ID 4 (PAT -> CCU, 18:00)
INSERT INTO seats (schedule_id, seat_class, seat_identifier, is_reserved) VALUES
(4, 'ECONOMY', '1A', FALSE), (4, 'ECONOMY', '1B', FALSE), (4, 'ECONOMY', '1C', FALSE),
(4, 'ECONOMY', '2A', FALSE), (4, 'ECONOMY', '2B', FALSE), (4, 'ECONOMY', '2C', FALSE);

-- For schedule ID 5 (CCU -> BLR, 20:30)
INSERT INTO seats (schedule_id, seat_class, seat_identifier, is_reserved) VALUES
(5, 'ECONOMY', '1A', FALSE), (5, 'ECONOMY', '1B', FALSE), (5, 'ECONOMY', '1C', FALSE),
(5, 'ECONOMY', '2A', FALSE), (5, 'ECONOMY', '2B', FALSE), (5, 'ECONOMY', '2C', FALSE);

