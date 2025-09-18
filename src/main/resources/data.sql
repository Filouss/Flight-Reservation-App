-- Data for Airport Table
INSERT INTO airport (id, airport_name, location) VALUES
(111, 'John F. Kennedy International Airport', 'New York, USA'),
(222, 'Los Angeles International Airport', 'Los Angeles, USA'),
(333, 'London Heathrow Airport', 'London, UK'),
(444, 'Tokyo Haneda Airport', 'Tokyo, Japan');

-- Data for Flight Table
INSERT INTO flight (id, departure_time, arrival_time, seat_count, price, origin_airport_id, destination_airport_id) VALUES
(111, '2025-03-04 10:00:00', '2025-03-04 14:00:00', 150, 350.00, 111, 222),
(222, '2025-02-05 09:00:00', '2025-02-05 19:00:00', 100, 500.00, 222, 333),
(333, '2025-01-06 08:30:00', '2025-01-06 16:00:00', 200, 650.00, 333, 444),
(444, '2025-01-07 07:00:00', '2025-01-07 22:00:00', 180, 700.00, 444, 111);

-- Data for User Table
INSERT INTO users (id, user_name, email, password, role, phone) VALUES
(111, 'Alex Johnson', 'alex.johnson@example.com', 'hashedpassword1', 'ROLE_ADMIN', '+123456789'),
(222, 'Sam Fisher', 'sam.fisher@example.com', 'hashedpassword2', 'ROLE_CUSTOMER', '+987654321'),
(333, 'Another User', 'another.user@example.com', 'hashedpassword3', 'ROLE_CUSTOMER', '+123123123');

-- Data for Reservation Table
INSERT INTO reservation (id, date, secure_code, pass_amount, trip_type, user_id) VALUES
(111, '2025-01-03 15:00:00', 'ABCD1234', 1, 'ONE_WAY', 222),
(222, '2025-01-03 15:30:00', 'EFGH5678', 2, 'ROUND_TRIP', 222),
(333, '2025-01-03 16:00:00', 'IJKL9012', 3, 'ONE_WAY', 111);


-- Data for Passenger Table
INSERT INTO passenger (id, first_name, last_name, luggage_type, reservation_id) VALUES
(111, 'John', 'Doe', 'PERSONAL', 111),
(222, 'Jane', 'Smith', 'OVERSIZED', 222),
(333, 'Alan', 'Turing', 'CHECKED', 333),
(444, 'Grace', 'Hopper', 'CABIN', 333);


-- Data for Airline Table
INSERT INTO airline (id, airline_name) VALUES
     (111, 'American Airlines'),
     (222, 'British Airways'),
     (333, 'Japan Airlines');


-- Data for Payment Table
INSERT INTO payment (id, reservation_id, price, payment_status) VALUES
(111, 111, 350.00, 'PAID'),
(222, 222, 1000.00, 'PENDING'),
(333, 333, 1950.00, 'FAILED');



INSERT INTO reservation_flight (reservation_id, flight_id) VALUES
(111, 111),
(222, 222),
(333, 333),
(333, 444);