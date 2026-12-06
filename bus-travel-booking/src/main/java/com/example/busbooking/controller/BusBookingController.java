package com.example.busbooking.controller;

import com.example.busbooking.entity.BusBooking;
import com.example.busbooking.service.BusBookingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/bus-bookings")
@CrossOrigin
public class BusBookingController {
    private final BusBookingService service;
    public BusBookingController(BusBookingService service) { this.service = service; }

    @GetMapping public List<BusBooking> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public BusBooking getById(@PathVariable Integer id) { return service.getById(id); }
    @PostMapping public ResponseEntity<BusBooking> create(@Valid @RequestBody BusBooking booking) {
        BusBooking saved = service.create(booking);
        return ResponseEntity.created(URI.create("/api/v1/bus-bookings/" + saved.getBookingId())).body(saved);
    }
    @PutMapping("/{id}") public BusBooking update(@PathVariable Integer id, @Valid @RequestBody BusBooking booking) { return service.update(id, booking); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Integer id) { service.delete(id); return ResponseEntity.noContent().build(); }

    @GetMapping("/reports/route") public List<BusBooking> route(@RequestParam String source, @RequestParam String dest) { return service.byRoute(source, dest); }
    @GetMapping("/reports/date") public List<BusBooking> date(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate travelDate) { return service.byDate(travelDate); }
    @GetMapping("/reports/passenger") public List<BusBooking> passenger(@RequestParam String passengerName) { return service.byPassenger(passengerName); }
}
