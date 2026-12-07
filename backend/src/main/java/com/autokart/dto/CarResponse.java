package com.autokart.dto;

import com.autokart.entity.Car;
import java.math.BigDecimal;
import java.util.List;

public record CarResponse(
        Long id,
        String name,
        Integer year,
        BigDecimal price,
        Integer km,
        String owner,
        String condition,
        String transmission,
        String fuelType,
        List<String> img,
        boolean available
) {
    public static CarResponse from(Car car) {
        return from(car, car.getPrice());
    }

    public static CarResponse from(Car car, BigDecimal price) {
        return new CarResponse(
                car.getId(),
                car.getName(),
                car.getYear(),
                price,
                car.getKm(),
                car.getOwner(),
                car.getCondition(),
                car.getTransmission(),
                car.getFuelType(),
                List.copyOf(car.getImageUrls()),
                car.isAvailable()
        );
    }
}
