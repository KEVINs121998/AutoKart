package com.autokart;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.autokart.entity.Car;
import com.autokart.service.CarPricePolicy;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class CarPricePolicyTest {

    private final Car car = new Car(
            "Test car", 2024, new BigDecimal("500000"), 1000, "1st Owner",
            "Good", "Manual", "Petrol", List.of());

    @Test
    void appliesConfiguredPriceOverrideWithoutChangingStoredPrice() {
        CarPricePolicy policy = new CarPricePolicy(new BigDecimal("100"));

        assertEquals(new BigDecimal("100"), policy.priceFor(car));
        assertEquals(new BigDecimal("500000"), car.getPrice());
    }
}
