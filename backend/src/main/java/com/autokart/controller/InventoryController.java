package com.autokart.controller;

import com.autokart.dto.CarResponse;
import com.autokart.service.InventoryService;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ResponseEntity<List<CarResponse>> getInventory(Principal principal) {
        return ResponseEntity.ok(inventoryService.getInventory(principal.getName()));
    }

    @PostMapping("/{carId}")
    public ResponseEntity<CarResponse> addCar(Principal principal, @PathVariable Long carId) {
        return ResponseEntity.status(201)
                .body(inventoryService.addCar(principal.getName(), carId));
    }

    @DeleteMapping("/{carId}")
    public ResponseEntity<Void> removeCar(Principal principal, @PathVariable Long carId) {
        inventoryService.removeCar(principal.getName(), carId);
        return ResponseEntity.noContent().build();
    }
}
