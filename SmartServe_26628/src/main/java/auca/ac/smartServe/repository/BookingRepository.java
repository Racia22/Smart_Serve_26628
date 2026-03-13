package auca.ac.smartServe.repository;



import auca.ac.smartServe.model.Booking;
import auca.ac.smartServe.model.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

   Page<Booking> findByClientId(Long clientId, Pageable pageable);
    Page<Booking> findByProviderId(Long providerId, Pageable pageable);
    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);
    Page<Booking> findByClientIdAndStatus(Long clientId, BookingStatus status, Pageable pageable);
}
