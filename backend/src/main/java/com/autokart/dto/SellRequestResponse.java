package com.autokart.dto;

import com.autokart.entity.SellRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SellRequestResponse(
        Long id,
        String customerName,
        String email,
        String phone,
        String carName,
        Integer year,
        Integer km,
        String owners,
        String condition,
        String transmission,
        String fuelType,
        BigDecimal expectedPrice,
        String location,
        String description,
        String image,
        String status,
        LocalDateTime submittedOn
) {
    public static SellRequestResponse from(SellRequest request) {
        return new SellRequestResponse(
                request.getId(),
                request.getCustomerName(),
                request.getEmail(),
                request.getPhone(),
                request.getCarName(),
                request.getYear(),
                request.getKm(),
                request.getOwners(),
                request.getCondition(),
                request.getTransmission(),
                request.getFuelType(),
                request.getExpectedPrice(),
                request.getLocation(),
                request.getDescription(),
                request.getImage(),
                titleCase(request.getStatus().name()),
                request.getSubmittedOn()
        );
    }

    private static String titleCase(String value) {
        return value.substring(0, 1) + value.substring(1).toLowerCase();
    }
}
