package com.autokart.controller;

import com.autokart.dto.EnquiryCreateRequest;
import com.autokart.dto.EnquiryResponse;
import com.autokart.service.EnquiryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/enquiries")
public class EnquiryController {

    private final EnquiryService enquiryService;

    public EnquiryController(EnquiryService enquiryService) {
        this.enquiryService = enquiryService;
    }

    @PostMapping
    public ResponseEntity<EnquiryResponse> submit(
            @Valid @RequestBody EnquiryCreateRequest request) {
        return ResponseEntity.status(201).body(enquiryService.submit(request));
    }
}
