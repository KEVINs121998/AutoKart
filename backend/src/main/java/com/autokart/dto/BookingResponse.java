package com.autokart.dto;

import com.autokart.entity.Booking;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BookingResponse(
        Long id,
        Long userId,
        String customerName,
        String email,
        String phone,
        Long carId,
        String carName,
        LocalDate bookingDate,
        BigDecimal amount,
        LocalDate createdAt
) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getUser().getId(),
                booking.getUser().getName(),
                booking.getUser().getEmail(),
                booking.getUser().getPno(),
                booking.getCar().getId(),
                booking.getCar().getName(),
                booking.getBookingDate(),
                booking.getAmount(),
                booking.getCreatedAt()
        );
    }
}
