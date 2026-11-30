
package com.busbooking.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.busbooking.entity.BusBooking;
import com.busbooking.repository.BusRepository;

@Service
public class BusBookingServiceImpl implements BusBookingService {

    private final BusRepository busRepository;

    public BusBookingServiceImpl(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    @Override
    public BusBooking addBooking(BusBooking booking) {
        validateBooking(booking, null);
        return busRepository.save(booking);
    }

    @Override
    public List<BusBooking> getAllBookings() {
        return busRepository.findAll();
    }

    @Override
    public BusBooking getBookingById(Integer id) {
        return busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    @Override
    public BusBooking updateBooking(Integer id, BusBooking booking) {
        BusBooking existing = getBookingById(id);

        validateBooking(booking, id);

        existing.setPassengerName(booking.getPassengerName());
        existing.setBusNumber(booking.getBusNumber());
        existing.setSource(booking.getSource());
        existing.setDestination(booking.getDestination());
        existing.setTravelDate(booking.getTravelDate());
        existing.setSeatNumber(booking.getSeatNumber());
        existing.setTicketFare(booking.getTicketFare());

        return busRepository.save(existing);
    }

    @Override
    public void cancelBooking(Integer id) {
        BusBooking booking = getBookingById(id);
        busRepository.delete(booking);
    }

    @Override
    public List<BusBooking> getBookingsByRoute(
            String source, String destination) {
        return busRepository
                .findBySourceIgnoreCaseAndDestinationIgnoreCase(
                        source, destination);
    }

    @Override
    public List<BusBooking> getBookingsByDate(LocalDate travelDate) {
        return busRepository.findByTravelDate(travelDate);
    }

    @Override
    public List<BusBooking> getBookingsByPassenger(String passengerName) {
        return busRepository.findByPassengerNameIgnoreCase(passengerName);
    }

    private void validateBooking(BusBooking booking, Integer bookingId) {

        if (booking.getSource() == null
                || booking.getDestination() == null
                || booking.getSource().trim().isEmpty()
                || booking.getDestination().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Source and destination are required");
        }

        if (booking.getSource().trim()
                .equalsIgnoreCase(booking.getDestination().trim())) {
            throw new IllegalArgumentException(
                    "Source and destination must be different");
        }

        if (booking.getSeatNumber() == null
                || booking.getSeatNumber() < 1
                || booking.getSeatNumber() > 50) {
            throw new IllegalArgumentException(
                    "Seat number must be between 1 and 50");
        }

        if (booking.getTravelDate() == null
                || booking.getTravelDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Travel date must be today or a future date");
        }

        if (booking.getBusNumber() == null
                || booking.getBusNumber().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Bus number is required");
        }

        if (booking.getTicketFare() == null
                || booking.getTicketFare() <= 0) {
            throw new IllegalArgumentException(
                    "Ticket fare must be greater than zero");
        }

        List<BusBooking> bookings =
                busRepository.findByTravelDate(booking.getTravelDate());

        for (BusBooking existing : bookings) {
            boolean sameBus = existing.getBusNumber()
                    .equalsIgnoreCase(booking.getBusNumber());

            boolean sameSeat = existing.getSeatNumber()
                    .equals(booking.getSeatNumber());

            boolean sameBooking = bookingId != null
                    && existing.getBookingID().equals(bookingId);

            if (sameBus && sameSeat && !sameBooking) {
                throw new IllegalArgumentException(
                        "This seat is already booked for this bus and date");
            }
        }
    }
}
