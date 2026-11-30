
package com.busbooking.service;

import java.time.LocalDate;
import java.util.List;

import com.busbooking.entity.BusBooking;

public interface BusBookingService {

    BusBooking addBooking(BusBooking booking);

    List<BusBooking> getAllBookings();

    BusBooking getBookingById(Integer id);

    BusBooking updateBooking(Integer id, BusBooking booking);

    void cancelBooking(Integer id);

    List<BusBooking> getBookingsByRoute(
            String source, String destination);

    List<BusBooking> getBookingsByDate(LocalDate travelDate);

    List<BusBooking> getBookingsByPassenger(String passengerName);
}
