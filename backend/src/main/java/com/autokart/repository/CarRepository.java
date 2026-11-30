package com.autokart.repository;

import com.autokart.entity.Car;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository extends JpaRepository<Car, Long> {
    List<Car> findByAvailableTrue();

    List<Car> findTop5ByOrderByIdDesc();
}
