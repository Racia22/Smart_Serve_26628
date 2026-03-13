package auca.ac.smartServe.service;

import auca.ac.smartServe.model.Booking;
import auca.ac.smartServe.model.enums.BookingStatus;
import auca.ac.smartServe.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    public Booking save(Booking booking) {
        return bookingRepository.save(booking);
    }

    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    // ADD THIS METHOD
    public Page<Booking> findAll(Pageable pageable) {
        return bookingRepository.findAll(pageable);
    }

    public Page<Booking> findByClient(Long clientId, Pageable pageable) {
        return bookingRepository.findByClientId(clientId, pageable);
    }

    public Page<Booking> findByProvider(Long providerId, Pageable pageable) {
        return bookingRepository.findByProviderId(providerId, pageable);
    }

    public Page<Booking> findByStatus(BookingStatus status, Pageable pageable) {
        return bookingRepository.findByStatus(status, pageable);
    }

    public void deleteById(Long id) {
        bookingRepository.deleteById(id);
    }
}
