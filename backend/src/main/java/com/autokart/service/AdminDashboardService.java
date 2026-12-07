package com.autokart.service;

import com.autokart.dto.CarResponse;
import com.autokart.dto.DashboardResponse;
import com.autokart.entity.Car;
import com.autokart.enums.Role;
import com.autokart.repository.CarRepository;
import com.autokart.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AdminDashboardService {

    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final CarPricePolicy carPricePolicy;

    public AdminDashboardService(
            CarRepository carRepository,
            UserRepository userRepository,
            CarPricePolicy carPricePolicy) {
        this.carRepository = carRepository;
        this.userRepository = userRepository;
        this.carPricePolicy = carPricePolicy;
    }

    public DashboardResponse getDashboard() {
        List<Car> cars = carRepository.findAll();
        long goodCars = 0;
        long damagedCars = 0;
        BigDecimal totalPrice = BigDecimal.ZERO;
        List<CarResponse> recentCars = new ArrayList<>();

        for (Car car : cars) {
            if ("Good".equalsIgnoreCase(car.getCondition())) {
                goodCars++;
            }
            if ("Accidental".equalsIgnoreCase(car.getCondition())
                    || "Flooded".equalsIgnoreCase(car.getCondition())) {
                damagedCars++;
            }
            totalPrice = totalPrice.add(carPricePolicy.priceFor(car));
        }
        for (Car car : carRepository.findTop5ByOrderByIdDesc()) {
            recentCars.add(CarResponse.from(car, carPricePolicy.priceFor(car)));
        }

        BigDecimal averagePrice = cars.isEmpty()
                ? BigDecimal.ZERO
                : totalPrice.divide(BigDecimal.valueOf(cars.size()), 2, RoundingMode.HALF_UP);

        return new DashboardResponse(
                cars.size(),
                goodCars,
                damagedCars,
                userRepository.countByRole(Role.USER),
                averagePrice,
                recentCars
        );
    }
}
