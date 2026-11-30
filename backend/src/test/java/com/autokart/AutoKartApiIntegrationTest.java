package com.autokart;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.autokart.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:autokart;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.jwt.secret=integration-test-secret-key-at-least-32-characters",
        "app.admin.name=Test Admin",
        "app.admin.email=admin@example.com",
        "app.admin.password=admin-test-password"
})
@AutoConfigureMockMvc
class AutoKartApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void corsAllowsCredentialedRequestsFromConfiguredFrontend() throws Exception {
        mockMvc.perform(options("/api/auth/me")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void customerCanRegisterLoginSelectACarAndCheckout() throws Exception {
        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isUnauthorized());

        String registerJson = """
                {
                  "fname":"Test Customer",
                  "address":"123 Sample Street",
                  "city":"Mumbai",
                  "email":"test.customer@example.com",
                  "pno":"9876543210",
                  "password":"password123",
                  "cpassword":"password123",
                  "terms":true
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("user"))
                .andExpect(jsonPath("$.password").doesNotExist());
        org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches(
                "password123",
                userRepository.findByEmailIgnoreCase("test.customer@example.com")
                        .orElseThrow().getPassword()));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isConflict());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"test.customer@example.com","password":"password123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test.customer@example.com"))
                .andExpect(jsonPath("$.token").doesNotExist())
                .andExpect(cookie().exists("AUTOKART_TOKEN"))
                .andReturn();

        String setCookieHeader = loginResult.getResponse().getHeader("Set-Cookie");
        org.junit.jupiter.api.Assertions.assertNotNull(setCookieHeader);
        org.junit.jupiter.api.Assertions.assertTrue(setCookieHeader.contains("HttpOnly"));
        org.junit.jupiter.api.Assertions.assertTrue(setCookieHeader.contains("SameSite=Lax"));
        String cookieValue = setCookieHeader.substring(
                "AUTOKART_TOKEN=".length(), setCookieHeader.indexOf(';'));
        Cookie tokenCookie = new Cookie("AUTOKART_TOKEN", cookieValue);

        mockMvc.perform(get("/api/auth/me").cookie(tokenCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Customer"));

        mockMvc.perform(put("/api/users/me")
                        .cookie(tokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Updated Customer",
                                  "pno":"9876543210",
                                  "city":"Pune",
                                  "address":"456 Updated Street"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Customer"))
                .andExpect(jsonPath("$.city").value("Pune"));

        mockMvc.perform(get("/api/cars").param("search", "Swift"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Maruti Swift"));
        mockMvc.perform(get("/api/cars/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.img.length()").value(4));

        mockMvc.perform(post("/api/inventory/1").cookie(tokenCookie))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(post("/api/inventory/1").cookie(tokenCookie))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/bookings/checkout").cookie(tokenCookie))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].carName").value("Maruti Swift"))
                .andExpect(jsonPath("$[0].customerName").value("Updated Customer"));

        mockMvc.perform(get("/api/bookings/me").cookie(tokenCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/inventory").cookie(tokenCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(post("/api/inventory/1").cookie(tokenCookie))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/admin/cars").cookie(tokenCookie))
                .andExpect(status().isForbidden());

        Cookie adminCookie = loginAdmin();
        MvcResult bookingResult = mockMvc.perform(get("/api/bookings/me").cookie(tokenCookie))
                .andExpect(status().isOk())
                .andReturn();
        long bookingId = objectMapper.readTree(
                bookingResult.getResponse().getContentAsString()).get(0).get("id").asLong();
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/admin/bookings/{id}", bookingId)
                        .cookie(adminCookie))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/cars/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));

        mockMvc.perform(get("/api/admin/dashboard").cookie(adminCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCars").value(20))
                .andExpect(jsonPath("$.totalUsers").value(1));
        mockMvc.perform(get("/api/admin/cars").cookie(adminCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(20));

        MvcResult createdCar = mockMvc.perform(post("/api/admin/cars")
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Integration Test Car",
                                  "year":2024,
                                  "price":1000000,
                                  "km":1000,
                                  "owner":"1st Owner",
                                  "condition":"Good",
                                  "transmission":"Automatic",
                                  "fuelType":"Electric",
                                  "img":["https://example.test/car.jpg"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fuelType").value("Electric"))
                .andReturn();
        long createdCarId = objectMapper.readTree(
                createdCar.getResponse().getContentAsString()).get("id").asLong();
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/admin/cars/{id}", createdCarId)
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Updated Integration Test Car",
                                  "year":2024,
                                  "price":1100000,
                                  "km":1500,
                                  "owner":"1st Owner",
                                  "condition":"Good",
                                  "transmission":"Automatic",
                                  "fuelType":"Hybrid",
                                  "img":["https://example.test/updated-car.jpg"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Integration Test Car"));
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/admin/cars/{id}", createdCarId)
                        .cookie(adminCookie))
                .andExpect(status().isNoContent());

        MvcResult sellRequestResult = mockMvc.perform(post("/api/sell-requests")
                        .cookie(tokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "carName":"Honda City",
                                  "year":2020,
                                  "km":30000,
                                  "owners":"1",
                                  "condition":"Good",
                                  "transmission":"Manual",
                                  "fuelType":"Petrol",
                                  "expectedPrice":750000,
                                  "location":"Mumbai",
                                  "description":"Well maintained car in good condition.",
                                  "image":"data:image/png;base64,AA=="
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("Pending"))
                .andReturn();
        JsonNode sellRequest = objectMapper.readTree(
                sellRequestResult.getResponse().getContentAsString());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/admin/sell-requests/{id}/status", sellRequest.get("id").asLong())
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"Approved"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Approved"));

        MvcResult logoutResult = mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isNoContent())
                .andReturn();
        org.junit.jupiter.api.Assertions.assertTrue(
                logoutResult.getResponse().getHeader("Set-Cookie").contains("Max-Age=0"));
    }

    @Test
    void contactFormCreatesEnquiryVisibleToAdminApi() throws Exception {
        mockMvc.perform(post("/api/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Contact Customer",
                                  "email":"contact@example.com",
                                  "phone":"9876543210",
                                  "message":"Please call me about a test drive."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subject").value("General enquiry"))
                .andExpect(jsonPath("$.status").value("New"));

        Cookie adminCookie = loginAdmin();
        MvcResult enquiryResult = mockMvc.perform(post("/api/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Second Contact",
                                  "email":"second@example.com",
                                  "message":"I would like to know about the showroom."
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode enquiry = objectMapper.readTree(enquiryResult.getResponse().getContentAsString());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/admin/enquiries/{id}/status", enquiry.get("id").asLong())
                        .cookie(adminCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"Read"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Read"));
    }

    private Cookie loginAdmin() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin@example.com","password":"admin-test-password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("admin"))
                .andReturn();
        String header = result.getResponse().getHeader("Set-Cookie");
        String value = header.substring("AUTOKART_TOKEN=".length(), header.indexOf(';'));
        return new Cookie("AUTOKART_TOKEN", value);
    }
}
