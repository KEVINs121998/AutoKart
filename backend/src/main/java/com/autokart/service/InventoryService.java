package com.autokart.service;

import com.autokart.dto.CarResponse;
import com.autokart.entity.Car;
import com.autokart.entity.InventoryItem;
import com.autokart.entity.User;
import com.autokart.exception.ConflictException;
import com.autokart.exception.NotFoundException;
import com.autokart.repository.CarRepository;
import com.autokart.repository.InventoryRepository;
import com.autokart.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final CarPricePolicy carPricePolicy;

    public InventoryService(
            InventoryRepository inventoryRepository,
            CarRepository carRepository,
            UserRepository userRepository,
            CarPricePolicy carPricePolicy) {
        this.inventoryRepository = inventoryRepository;
        this.carRepository = carRepository;
        this.userRepository = userRepository;
        this.carPricePolicy = carPricePolicy;
    }

    public List<CarResponse> getInventory(String email) {
        List<CarResponse> result = new ArrayList<>();
        for (InventoryItem item : inventoryRepository.findByUserEmailIgnoreCase(email)) {
            result.add(CarResponse.from(
                    item.getCar(), carPricePolicy.priceFor(item.getCar())));
        }
        return result;
    }

    public CarResponse addCar(String email, Long carId) {
        User user = findUser(email);
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new NotFoundException("Car not found."));
        if (!car.isAvailable()) {
            throw new ConflictException("This car is no longer available.");
        }
        if (inventoryRepository.findByUserEmailIgnoreCaseAndCarId(email, carId).isPresent()) {
            throw new ConflictException("Car is already in your inventory.");
        }
        inventoryRepository.save(new InventoryItem(user, car));
        return CarResponse.from(car, carPricePolicy.priceFor(car));
    }

    public void removeCar(String email, Long carId) {
        InventoryItem item = inventoryRepository
                .findByUserEmailIgnoreCaseAndCarId(email, carId)
                .orElseThrow(() -> new NotFoundException("Car is not in your inventory."));
        inventoryRepository.delete(item);
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Account not found."));
    }
}
