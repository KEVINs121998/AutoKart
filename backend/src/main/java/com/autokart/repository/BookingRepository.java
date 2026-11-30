package com.autokart.repository;

import com.autokart.entity.Booking;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String email);

    boolean existsByCarId(Long carId);

    boolean existsByUserId(Long userId);

    List<Booking> findByBookingDateGreaterThanEqualOrderByBookingDateAsc(LocalDate date);
}
