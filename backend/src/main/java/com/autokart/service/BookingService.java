package com.autokart.service;

import com.autokart.dto.BookingResponse;
import com.autokart.entity.Booking;
import com.autokart.exception.NotFoundException;
import com.autokart.repository.BookingRepository;
import com.autokart.repository.UserRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    public List<BookingResponse> getMyBookings(String email) {
        List<BookingResponse> result = new ArrayList<>();
        for (Booking booking : bookingRepository.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email)) {
            result.add(BookingResponse.from(booking));
        }
        return result;
    }

    public List<BookingResponse> getAllBookings() {
        List<BookingResponse> result = new ArrayList<>();
        for (Booking booking :
                bookingRepository.findByBookingDateGreaterThanEqualOrderByBookingDateAsc(
                        LocalDate.now())) {
            result.add(BookingResponse.from(booking));
        }
        return result;
    }

    @Transactional
    public void deleteBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking not found."));
        booking.getCar().setAvailable(true);
        bookingRepository.delete(booking);
    }
}
