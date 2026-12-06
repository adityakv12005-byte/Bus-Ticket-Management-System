CREATE DATABASE IF NOT EXISTS bus_booking_db;
USE bus_booking_db;
CREATE TABLE IF NOT EXISTS BusBookings (
    BookingID INT PRIMARY KEY AUTO_INCREMENT,
    PassengerName VARCHAR(100) NOT NULL,
    BusNumber VARCHAR(20) NOT NULL,
    Source VARCHAR(50) NOT NULL,
    Destination VARCHAR(50) NOT NULL,
    TravelDate DATE NOT NULL,
    SeatNumber INT NOT NULL,
    TicketFare DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_seat_number CHECK (SeatNumber BETWEEN 1 AND 50),
    CONSTRAINT chk_ticket_fare CHECK (TicketFare > 0),
    INDEX idx_bus_date_seat (BusNumber, TravelDate, SeatNumber),
    INDEX idx_travel_date (TravelDate)
);
