package com.autokart.service;

import com.autokart.exception.PaymentConfigurationException;
import com.autokart.exception.PaymentProviderException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class RazorpayGateway {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String keyId;
    private final String keySecret;

    public RazorpayGateway(
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper,
            @Value("${razorpay.key-id:}") String keyId,
            @Value("${razorpay.key-secret:}") String keySecret) {
        this.restClient = restClientBuilder
                .baseUrl("https://api.razorpay.com/v1")
                .build();
        this.objectMapper = objectMapper;
        this.keyId = keyId;
        this.keySecret = keySecret;
    }

    public String getTestKeyId() {
        requireTestCredentials();
        return keyId;
    }

    public String createOrder(long amountPaise, String receipt) {
        requireTestCredentials();
        try {
            JsonNode response = restClient.post()
                    .uri("/orders")
                    .headers(headers -> headers.setBasicAuth(keyId, keySecret))
                    .body(Map.of(
                            "amount", amountPaise,
                            "currency", "INR",
                            "receipt", receipt))
                    .retrieve()
                    .body(JsonNode.class);
            String orderId = response == null ? null : response.path("id").asText(null);
            if (orderId == null || orderId.isBlank()) {
                throw new PaymentProviderException(
                        "Razorpay did not return a valid payment order.");
            }
            return orderId;
        } catch (RestClientResponseException exception) {
            throw new PaymentProviderException(
                    "Razorpay rejected the order (HTTP " + exception.getStatusCode().value()
                            + "): " + getProviderError(exception), exception);
        } catch (RestClientException exception) {
            throw new PaymentProviderException(
                    "Could not connect to Razorpay to create the order. Check the backend "
                            + "internet connection and try again.", exception);
        }
    }

    public boolean verifySignature(String orderId, String paymentId, String signature) {
        requireTestCredentials();
        if (signature == null || signature.isBlank()) {
            return false;
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(
                    keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] expected = HexFormat.of().formatHex(
                    mac.doFinal((orderId + "|" + paymentId).getBytes(StandardCharsets.UTF_8)))
                    .getBytes(StandardCharsets.US_ASCII);
            byte[] supplied = signature.getBytes(StandardCharsets.US_ASCII);
            return MessageDigest.isEqual(expected, supplied);
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            throw new IllegalStateException("Unable to verify the Razorpay payment signature.",
                    exception);
        }
    }

    private void requireTestCredentials() {
        if (keyId.isBlank() || keySecret.isBlank() || !keyId.startsWith("rzp_test_")) {
            throw new PaymentConfigurationException(
                    "Razorpay test mode is unavailable. Configure RAZORPAY_KEY_ID with an "
                            + "rzp_test_ key and RAZORPAY_KEY_SECRET.");
        }
    }

    private String getProviderError(RestClientResponseException exception) {
        try {
            JsonNode error = objectMapper.readTree(exception.getResponseBodyAsString())
                    .path("error");
            String code = error.path("code").asText("");
            String description = error.path("description").asText("");
            if (!code.isBlank() && !description.isBlank()) {
                return code + ": " + description;
            }
            if (!description.isBlank()) {
                return description;
            }
        } catch (JsonProcessingException ignored) {
            return "Razorpay returned an unreadable error response.";
        }
        return "Check that the test key ID and secret are valid and that the order amount "
                + "is accepted.";
    }
}
