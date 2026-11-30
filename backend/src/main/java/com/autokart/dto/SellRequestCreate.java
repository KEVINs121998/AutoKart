package com.autokart.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record SellRequestCreate(
        @NotBlank @Size(max = 150) String carName,
        @NotNull @Min(1990) @Max(2100) Integer year,
        @NotNull @Min(0) Integer km,
        @NotBlank @Size(max = 30) String owners,
        @NotBlank @Size(max = 40) String condition,
        @NotBlank @Size(max = 40) String transmission,
        @NotBlank @Size(max = 40) String fuelType,
        @NotNull @DecimalMin(value = "0.01") BigDecimal expectedPrice,
        @NotBlank @Size(max = 150) String location,
        @NotBlank @Size(max = 2000) String description,
        @NotBlank @Size(max = 7_000_000) String image
) {
}
