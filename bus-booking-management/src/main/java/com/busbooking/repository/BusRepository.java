
package com.busbooking.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.busbooking.entity.BusBooking;

public interface BusRepository extends JpaRepository<BusBooking, Integer> {

    List<BusBooking> findBySourceIgnoreCaseAndDestinationIgnoreCase(
            String source, String destination);

    List<BusBooking> findByTravelDate(LocalDate travelDate);

    List<BusBooking> findByPassengerNameIgnoreCase(String passengerName);

    boolean existsByBusNumberAndTravelDateAndSeatNumber(
            String busNumber, LocalDate travelDate, Integer seatNumber);
}
