package com.autokart.service;

import com.autokart.dto.CarRequest;
import com.autokart.dto.CarResponse;
import com.autokart.entity.Car;
import com.autokart.exception.BadRequestException;
import com.autokart.exception.NotFoundException;
import com.autokart.repository.CarRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final CarPricePolicy carPricePolicy;

    public CarService(CarRepository carRepository, CarPricePolicy carPricePolicy) {
        this.carRepository = carRepository;
        this.carPricePolicy = carPricePolicy;
    }

    public List<CarResponse> getAvailableCars(
            String search, String condition, Integer year,
            BigDecimal minPrice, BigDecimal maxPrice, String sort) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BadRequestException("Minimum price cannot be greater than maximum price.");
        }

        List<CarResponse> result = new ArrayList<>();
        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);

        for (Car car : carRepository.findByAvailableTrue()) {
            boolean matches = car.getName().toLowerCase(Locale.ROOT).contains(normalizedSearch);
            matches = matches && (condition == null || condition.isBlank()
                    || car.getCondition().equalsIgnoreCase(condition));
            matches = matches && (year == null || car.getYear().equals(year));
            BigDecimal price = carPricePolicy.priceFor(car);
            matches = matches && (minPrice == null || price.compareTo(minPrice) >= 0);
            matches = matches && (maxPrice == null || price.compareTo(maxPrice) <= 0);
            if (matches) {
                result.add(CarResponse.from(car, price));
            }
        }

        sortCars(result, sort);
        return result;
    }

    public List<CarResponse> getAllCarsForAdmin() {
        List<CarResponse> cars = new ArrayList<>();
        for (Car car : carRepository.findAll()) {
            cars.add(CarResponse.from(car, carPricePolicy.priceFor(car)));
        }
        return cars;
    }

    public CarResponse getCar(Long id) {
        Car car = findCar(id);
        return CarResponse.from(car, carPricePolicy.priceFor(car));
    }

    public CarResponse createCar(CarRequest request) {
        Car car = new Car(
                request.name().trim(),
                request.year(),
                request.price(),
                request.km(),
                request.owner(),
                request.condition(),
                request.transmission(),
                request.fuelType() == null || request.fuelType().isBlank()
                        ? "Other" : request.fuelType(),
                request.img()
        );
        return CarResponse.from(carRepository.save(car), carPricePolicy.priceFor(car));
    }

    @Transactional
    public CarResponse updateCar(Long id, CarRequest request) {
        Car car = findCar(id);
        car.setName(request.name().trim());
        car.setYear(request.year());
        car.setPrice(request.price());
        car.setKm(request.km());
        car.setOwner(request.owner());
        car.setCondition(request.condition());
        car.setTransmission(request.transmission());
        car.setFuelType(request.fuelType() == null || request.fuelType().isBlank()
                ? "Other" : request.fuelType());
        car.setImageUrls(request.img());
        return CarResponse.from(carRepository.save(car), carPricePolicy.priceFor(car));
    }

    public void deleteCar(Long id) {
        carRepository.delete(findCar(id));
    }

    private Car findCar(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Car not found."));
    }

    private void sortCars(List<CarResponse> cars, String sort) {
        if ("priceLow".equalsIgnoreCase(sort)) {
            cars.sort(Comparator.comparing(CarResponse::price));
        } else if ("priceHigh".equalsIgnoreCase(sort)) {
            cars.sort(Comparator.comparing(CarResponse::price).reversed());
        } else if ("newest".equalsIgnoreCase(sort)) {
            cars.sort(Comparator.comparing(CarResponse::year).reversed());
        } else if ("oldest".equalsIgnoreCase(sort)) {
            cars.sort(Comparator.comparing(CarResponse::year));
        }
    }
}
