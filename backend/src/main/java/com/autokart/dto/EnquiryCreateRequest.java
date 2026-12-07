package com.autokart.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnquiryCreateRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 150) String email,
        @Size(max = 20)
        @Pattern(regexp = "^$|^\\+?[0-9][0-9 ()-]{6,17}[0-9]$",
                message = "Enter a valid phone number")
        String phone,
        @Size(max = 150) String subject,
        @NotBlank @Size(min = 10, max = 3000) String message
) {
}
