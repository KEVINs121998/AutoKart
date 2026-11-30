package com.autokart.controller;

import com.autokart.dto.SellRequestResponse;
import com.autokart.dto.UpdateStatusRequest;
import com.autokart.service.SellRequestService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/sell-requests")
public class AdminSellRequestController {

    private final SellRequestService sellRequestService;

    public AdminSellRequestController(SellRequestService sellRequestService) {
        this.sellRequestService = sellRequestService;
    }

    @GetMapping
    public ResponseEntity<List<SellRequestResponse>> getRequests() {
        return ResponseEntity.ok(sellRequestService.getAllRequests());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<SellRequestResponse> updateStatus(
            @PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(sellRequestService.updateStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id) {
        sellRequestService.deleteRequest(id);
        return ResponseEntity.noContent().build();
    }
}
