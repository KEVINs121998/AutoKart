package com.autokart.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        long totalCars,
        long goodCars,
        long damagedCars,
        long totalUsers,
        BigDecimal averagePrice,
        List<CarResponse> recentCars
) {
}
