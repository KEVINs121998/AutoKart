package com.autokart.repository;

import com.autokart.entity.InventoryItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {
    List<InventoryItem> findByUserEmailIgnoreCase(String email);

    Optional<InventoryItem> findByUserEmailIgnoreCaseAndCarId(String email, Long carId);

    void deleteByUserEmailIgnoreCaseAndCarId(String email, Long carId);

    void deleteByUserEmailIgnoreCaseAndCarIdIn(String email, List<Long> carIds);

    void deleteByUserEmailIgnoreCase(String email);
}
