package com.autokart.service;

import com.autokart.dto.BookingResponse;
import com.autokart.entity.Booking;
import com.autokart.entity.Car;
import com.autokart.entity.InventoryItem;
import com.autokart.entity.User;
import com.autokart.exception.BadRequestException;
import com.autokart.exception.ConflictException;
import com.autokart.exception.NotFoundException;
import com.autokart.repository.BookingRepository;
import com.autokart.repository.InventoryRepository;
import com.autokart.repository.UserRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            InventoryRepository inventoryRepository,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.inventoryRepository = inventoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<BookingResponse> checkout(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Account not found."));
        List<InventoryItem> items = inventoryRepository.findByUserEmailIgnoreCase(email);
        if (items.isEmpty()) {
            throw new BadRequestException("Add at least one available car before checkout.");
        }

        LocalDate today = LocalDate.now();
        List<BookingResponse> result = new ArrayList<>();
        for (InventoryItem item : items) {
            Car car = item.getCar();
            if (!car.isAvailable() || bookingRepository.existsByCarId(car.getId())) {
                throw new ConflictException("A selected car is no longer available.");
            }
            Booking booking = new Booking(user, car, today, today, car.getPrice());
            car.setAvailable(false);
            result.add(BookingResponse.from(bookingRepository.save(booking)));
        }

        inventoryRepository.deleteAll(items);
        return result;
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
