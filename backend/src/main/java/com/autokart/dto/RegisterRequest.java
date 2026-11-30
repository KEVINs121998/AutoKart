package com.autokart.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank
        @Size(min = 3, max = 100)
        @Pattern(regexp = "^[A-Za-z ]+$", message = "Name can contain only letters and spaces")
        String fname,

        @NotBlank
        @Size(min = 10, max = 500)
        String address,

        @NotBlank
        @Size(min = 2, max = 150)
        @Pattern(regexp = "^[A-Za-z ]+$", message = "City can contain only letters and spaces")
        String city,

        @NotBlank
        @Email
        @Size(max = 150)
        String email,

        @NotBlank
        @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Enter a valid 10-digit phone number")
        String pno,

        @NotBlank
        @Size(min = 8, max = 100)
        String password,

        @NotBlank
        String cpassword,

        Boolean terms
) {
}
