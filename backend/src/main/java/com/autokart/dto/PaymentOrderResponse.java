package com.autokart.dto;

public record PaymentOrderResponse(
        String keyId,
        String orderId,
        long amount,
        String currency
) {
}
