package com.autokart.service;

import com.autokart.entity.Car;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CarPricePolicy {

    private final BigDecimal testPrice;

    public CarPricePolicy(
            @Value("${app.test-car-price:100}") BigDecimal testPrice) {
        this.testPrice = testPrice;
    }

    public BigDecimal priceFor(Car car) {
        return testPrice.signum() > 0 ? testPrice : car.getPrice();
    }
}
