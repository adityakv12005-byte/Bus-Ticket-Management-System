
package com.busbooking.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.busbooking.entity.BusBooking;
import com.busbooking.service.BusBookingService;

@RestController
@RequestMapping("/api/v1/bus-bookings")
public class BusBookingController {

    private final BusBookingService bookingService;

    public BusBookingController(BusBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BusBooking addBooking(@RequestBody BusBooking booking) {
        return bookingService.addBooking(booking);
    }

    @GetMapping
    public List<BusBooking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @GetMapping("/{id}")
    public BusBooking getBookingById(@PathVariable Integer id) {
        return bookingService.getBookingById(id);
    }

    @PutMapping("/{id}")
    public BusBooking updateBooking(
            @PathVariable Integer id,
            @RequestBody BusBooking booking) {
        return bookingService.updateBooking(id, booking);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelBooking(@PathVariable Integer id) {
        bookingService.cancelBooking(id);
    }

    @GetMapping("/reports/route")
    public List<BusBooking> getBookingsByRoute(
            @RequestParam String source,
            @RequestParam String dest) {
        return bookingService.getBookingsByRoute(source, dest);
    }

    @GetMapping("/reports/date")
    public List<BusBooking> getBookingsByDate(
            @RequestParam LocalDate travelDate) {
        return bookingService.getBookingsByDate(travelDate);
    }

    @GetMapping("/reports/passenger")
    public List<BusBooking> getBookingsByPassenger(
            @RequestParam String passengerName) {
        return bookingService.getBookingsByPassenger(passengerName);
    }
}
