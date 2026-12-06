package com.example.busbooking.repository;

import com.example.busbooking.entity.BusBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface BusRepository extends JpaRepository<BusBooking, Integer> {
    List<BusBooking> findBySourceIgnoreCaseAndDestinationIgnoreCase(String source, String destination);
    List<BusBooking> findByTravelDate(LocalDate travelDate);
    List<BusBooking> findByPassengerNameIgnoreCase(String passengerName);
    boolean existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumberAndBookingIdNot(String busNumber, LocalDate travelDate, Integer seatNumber, Integer bookingId);
    boolean existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumber(String busNumber, LocalDate travelDate, Integer seatNumber);
}
