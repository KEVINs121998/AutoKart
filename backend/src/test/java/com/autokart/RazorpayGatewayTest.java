package com.autokart;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.autokart.exception.PaymentConfigurationException;
import com.autokart.exception.PaymentProviderException;
import com.autokart.service.RazorpayGateway;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

class RazorpayGatewayTest {

    private MockRestServiceServer server;

    @AfterEach
    void verifyMockServer() {
        if (server != null) {
            server.verify();
        }
    }

    @Test
    void verifiesSignatureForTheOrderAndPaymentPair() throws Exception {
        String keySecret = "test_secret";
        String orderId = "order_test_123";
        String paymentId = "pay_test_123";
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String signature = HexFormat.of().formatHex(mac.doFinal(
                (orderId + "|" + paymentId).getBytes(StandardCharsets.UTF_8)));
        RazorpayGateway gateway =
                new RazorpayGateway(
                        RestClient.builder(), new ObjectMapper(), "rzp_test_public", keySecret);

        assertTrue(gateway.verifySignature(orderId, paymentId, signature));
        assertFalse(gateway.verifySignature(orderId, paymentId, "invalid_signature"));
        assertFalse(gateway.verifySignature(orderId, "different_payment", signature));
    }

    @Test
    void refusesLiveCredentialsForTestMode() {
        RazorpayGateway gateway =
                new RazorpayGateway(
                        RestClient.builder(), new ObjectMapper(), "rzp_live_key", "live_secret");

        assertThrows(PaymentConfigurationException.class,
                () -> gateway.verifySignature("order_id", "payment_id", "signature"));
    }

    @Test
    void reportsRazorpayRejectionReasonWithoutExposingCredentials() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        server = MockRestServiceServer.bindTo(restClientBuilder).build();
        server.expect(requestTo("https://api.razorpay.com/v1/orders"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {
                                  "error": {
                                    "code": "BAD_REQUEST_ERROR",
                                    "description": "Authentication failed"
                                  }
                                }
                                """));
        RazorpayGateway gateway = new RazorpayGateway(
                restClientBuilder,
                new ObjectMapper(),
                "rzp_test_public",
                "test_secret");

        PaymentProviderException exception = assertThrows(
                PaymentProviderException.class,
                () -> gateway.createOrder(10000, "receipt_test"));

        assertTrue(exception.getMessage().contains("HTTP 400"));
        assertTrue(exception.getMessage().contains("Authentication failed"));
        assertFalse(exception.getMessage().contains("test_secret"));
    }
}
