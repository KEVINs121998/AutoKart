package com.autokart.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record CarRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull @Min(1990) @Max(2100) Integer year,
        @NotNull @DecimalMin(value = "0.01") BigDecimal price,
        @NotNull @Min(0) Integer km,
        @NotBlank @Size(max = 40) String owner,
        @NotBlank @Size(max = 40) String condition,
        @NotBlank @Size(max = 40) String transmission,
        @Size(max = 40) String fuelType,
        @NotEmpty @Size(max = 10) List<@NotBlank @Size(max = 2000) String> img
) {
}
