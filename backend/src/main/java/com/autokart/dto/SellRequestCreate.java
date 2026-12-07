package com.autokart.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record SellRequestCreate(
        @NotBlank @Size(min = 2, max = 150) String carName,
        @NotNull @Min(1990) @Max(2100) Integer year,
        @NotNull @Min(0) @Max(1_000_000) Integer km,
        @NotBlank @Pattern(regexp = "^(1|2|3|4\\+)$",
                message = "Select a valid number of previous owners") String owners,
        @NotBlank @Pattern(regexp = "^(Excellent|Good|Average|Accidental|Flooded)$",
                message = "Select a valid car condition") String condition,
        @NotBlank @Pattern(regexp = "^(Manual|Automatic)$",
                message = "Select a valid transmission") String transmission,
        @NotBlank @Pattern(regexp = "^(Petrol|Diesel|CNG|Electric|Hybrid)$",
                message = "Select a valid fuel type") String fuelType,
        @NotNull @DecimalMin(value = "0.01") @DecimalMax(
                value = "1000000000", message = "Expected price is too high")
        BigDecimal expectedPrice,
        @NotBlank @Size(min = 2, max = 150) String location,
        @NotBlank @Size(min = 10, max = 2000) String description,
        @NotBlank @Size(max = 7_000_000)
        @Pattern(regexp = "^data:image/(png|jpeg|webp);base64,[A-Za-z0-9+/]+={0,2}$",
                message = "Upload a valid PNG, JPEG, or WebP image")
        String image
) {
}
