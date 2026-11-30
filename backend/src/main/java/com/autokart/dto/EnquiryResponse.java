package com.autokart.dto;

import com.autokart.entity.Enquiry;
import java.time.LocalDate;

public record EnquiryResponse(
        Long id,
        String name,
        String email,
        String phone,
        String subject,
        String message,
        LocalDate date,
        String status
) {
    public static EnquiryResponse from(Enquiry enquiry) {
        String status = enquiry.getStatus().name();
        return new EnquiryResponse(
                enquiry.getId(),
                enquiry.getName(),
                enquiry.getEmail(),
                enquiry.getPhone(),
                enquiry.getSubject(),
                enquiry.getMessage(),
                enquiry.getDate(),
                status.substring(0, 1) + status.substring(1).toLowerCase()
        );
    }
}
