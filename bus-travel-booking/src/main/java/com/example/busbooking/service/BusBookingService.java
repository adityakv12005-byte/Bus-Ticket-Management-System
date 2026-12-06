package com.example.busbooking.service;

import com.example.busbooking.entity.BusBooking;
import com.example.busbooking.repository.BusRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class BusBookingService {
    private final BusRepository repository;
    public BusBookingService(BusRepository repository) { this.repository = repository; }

    public List<BusBooking> getAll() { return repository.findAll(); }
    public BusBooking getById(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
    }

    @Transactional
    public BusBooking create(BusBooking booking) {
        normalizeAndValidate(booking);
        if (repository.existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumber(booking.getBusNumber(), booking.getTravelDate(), booking.getSeatNumber()))
            throw new IllegalArgumentException("This seat is already booked for this bus and travel date.");
        booking.setBookingId(null);
        return repository.save(booking);
    }

    @Transactional
    public BusBooking update(Integer id, BusBooking booking) {
        getById(id);
        normalizeAndValidate(booking);
        if (repository.existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumberAndBookingIdNot(booking.getBusNumber(), booking.getTravelDate(), booking.getSeatNumber(), id))
            throw new IllegalArgumentException("This seat is already booked for this bus and travel date.");
        booking.setBookingId(id);
        return repository.save(booking);
    }

    @Transactional
    public void delete(Integer id) {
        BusBooking existing = getById(id);
        repository.delete(existing);
    }

    public List<BusBooking> byRoute(String source, String destination) {
        if (source == null || source.isBlank() || destination == null || destination.isBlank()) throw new IllegalArgumentException("Source and destination are required.");
        return repository.findBySourceIgnoreCaseAndDestinationIgnoreCase(source.trim(), destination.trim());
    }
    public List<BusBooking> byDate(LocalDate date) { return repository.findByTravelDate(date); }
    public List<BusBooking> byPassenger(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Passenger name is required.");
        return repository.findByPassengerNameIgnoreCase(name.trim());
    }

    private void normalizeAndValidate(BusBooking b) {
        b.setPassengerName(trim(b.getPassengerName()));
        b.setBusNumber(trim(b.getBusNumber()));
        b.setSource(trim(b.getSource()));
        b.setDestination(trim(b.getDestination()));
        if (b.getSource().equalsIgnoreCase(b.getDestination())) throw new IllegalArgumentException("Source and destination must be different.");
        if (b.getTravelDate() == null || b.getTravelDate().isBefore(LocalDate.now())) throw new IllegalArgumentException("Travel date must be today or a future date.");
        if (b.getSeatNumber() == null || b.getSeatNumber() < 1 || b.getSeatNumber() > 50) throw new IllegalArgumentException("Seat number must be between 1 and 50.");
        if (b.getTicketFare() == null || b.getTicketFare().signum() <= 0) throw new IllegalArgumentException("Ticket fare must be greater than zero.");
    }
    private String trim(String value) { return value == null ? "" : value.trim(); }
}
