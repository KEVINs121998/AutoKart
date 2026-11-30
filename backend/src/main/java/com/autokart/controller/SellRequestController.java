package com.autokart.controller;

import com.autokart.dto.SellRequestCreate;
import com.autokart.dto.SellRequestResponse;
import com.autokart.service.SellRequestService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sell-requests")
public class SellRequestController {

    private final SellRequestService sellRequestService;

    public SellRequestController(SellRequestService sellRequestService) {
        this.sellRequestService = sellRequestService;
    }

    @PostMapping
    public ResponseEntity<SellRequestResponse> submit(
            Principal principal, @Valid @RequestBody SellRequestCreate request) {
        return ResponseEntity.status(201)
                .body(sellRequestService.submit(principal.getName(), request));
    }

    @GetMapping("/me")
    public ResponseEntity<List<SellRequestResponse>> getMyRequests(Principal principal) {
        return ResponseEntity.ok(sellRequestService.getMyRequests(principal.getName()));
    }
}
