package auca.ac.smartServe.controller;

import auca.ac.smartServe.model.Booking;
import auca.ac.smartServe.model.enums.BookingStatus;
import auca.ac.smartServe.service.BookingService;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
     public Booking create(@RequestBody Booking booking) {
    booking.setBookingDate(LocalDateTime.now());
    return bookingService.save(booking);
}

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getById(@PathVariable Long id) {
        return bookingService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Page<Booking> getAll(Pageable pageable) {
        return bookingService.findAll(pageable);
    }

    @GetMapping("/client/{clientId}")
    public Page<Booking> getByClient(@PathVariable Long clientId, Pageable pageable) {
        return bookingService.findByClient(clientId, pageable);
    }

    @GetMapping("/provider/{providerId}")
    public Page<Booking> getByProvider(@PathVariable Long providerId, Pageable pageable) {
        return bookingService.findByProvider(providerId, pageable);
    }

    @GetMapping("/status/{status}")
    public Page<Booking> getByStatus(@PathVariable BookingStatus status, Pageable pageable) {
        return bookingService.findByStatus(status, pageable);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Booking> updateStatus(@PathVariable Long id, @RequestBody BookingStatus status) {
        return bookingService.findById(id)
                .map(existing -> {
                    existing.setStatus(status);
                    return ResponseEntity.ok(bookingService.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Booking> update(@PathVariable Long id, @RequestBody Booking booking) {
        return bookingService.findById(id)
                .map(existing -> {
                    booking.setId(id);
                    return ResponseEntity.ok(bookingService.save(booking));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Booking> partialUpdate(@PathVariable Long id, @RequestBody java.util.Map<String, Object> updates) {
        return bookingService.findById(id)
                .map(existing -> {
                    if (updates.containsKey("notes")) existing.setNotes((String) updates.get("notes"));
                    if (updates.containsKey("status")) existing.setStatus(BookingStatus.valueOf((String) updates.get("status")));
                    if (updates.containsKey("scheduledDate")) existing.setScheduledDate(LocalDateTime.parse((String) updates.get("scheduledDate")));
                    return ResponseEntity.ok(bookingService.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (bookingService.findById(id).isPresent()) {
            bookingService.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
