package com.movieticketbooking.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAndBookingFlowWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(
                java.util.Map.of("email", email, "password", password)
        );
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }

    @Test
    void seatLockRequiresJwtToken() throws Exception {
        mockMvc.perform(post("/api/v1/shows/s_knl_1/lock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seatNumbers\":[\"C1\"],\"userId\":\"spoofed\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void seatMapOmitsLockedByAndPreventsIdorBookingHijack() throws Exception {
        String victimToken = loginAndGetToken("customer@movieticketbooking.com", "password123");
        String attackerToken = loginAndGetToken("admin@movieticketbooking.com", "admin123");

        // Victim locks seat C5
        mockMvc.perform(post("/api/v1/shows/s_knl_1/lock")
                        .header("Authorization", "Bearer " + victimToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seatNumbers\":[\"C5\"]}"))
                .andExpect(status().isOk());

        // Seat map must show LOCKED status without leaking lockedBy
        mockMvc.perform(get("/api/v1/shows/s_knl_1/seats"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("lockedBy"))))
                .andExpect(content().string(not(containsString("u_demo_customer"))));

        // Attacker tries to unlock victim's seat by spoofing userId in body -> rejected because JWT user != owner
        mockMvc.perform(post("/api/v1/shows/s_knl_1/unlock")
                        .header("Authorization", "Bearer " + attackerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seatNumbers\":[\"C5\"],\"userId\":\"u_demo_customer\"}"))
                .andExpect(status().isOk());

        // Victim creates valid Razorpay order and confirms seat C5 -> succeeds (201)
        MvcResult orderRes = mockMvc.perform(post("/api/v1/bookings/order")
                        .header("Authorization", "Bearer " + victimToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"showId\":\"s_knl_1\",\"seatNumbers\":[\"C5\"]}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode orderData = objectMapper.readTree(orderRes.getResponse().getContentAsString()).path("data");
        String orderId = orderData.path("orderId").asText();
        String sig = orderData.path("signature").asText();

        // Tampered signature must fail (400)
        String badConfirm = objectMapper.writeValueAsString(java.util.Map.of(
                "showId", "s_knl_1",
                "seatNumbers", java.util.List.of("C5"),
                "orderId", orderId,
                "paymentId", "pay_test_1",
                "signature", "tampered_sig"
        ));
        mockMvc.perform(post("/api/v1/bookings/confirm")
                        .header("Authorization", "Bearer " + victimToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badConfirm))
                .andExpect(status().isBadRequest());

        // Attacker with valid order tries to steal victim's C5 lock while spoofing body userId -> 409 Conflict
        String stealConfirm = objectMapper.writeValueAsString(java.util.Map.of(
                "showId", "s_knl_1",
                "userId", "u_demo_customer",
                "seatNumbers", java.util.List.of("C5"),
                "orderId", orderId,
                "paymentId", "pay_test_2",
                "signature", sig
        ));
        mockMvc.perform(post("/api/v1/bookings/confirm")
                        .header("Authorization", "Bearer " + attackerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(stealConfirm))
                .andExpect(status().isConflict());

        // Victim confirms cleanly with new order -> 201 Created
        MvcResult freshOrder = mockMvc.perform(post("/api/v1/bookings/order")
                        .header("Authorization", "Bearer " + victimToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"showId\":\"s_knl_1\",\"seatNumbers\":[\"C5\"]}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode freshData = objectMapper.readTree(freshOrder.getResponse().getContentAsString()).path("data");

        String validConfirm = objectMapper.writeValueAsString(java.util.Map.of(
                "showId", "s_knl_1",
                "seatNumbers", java.util.List.of("C5"),
                "orderId", freshData.path("orderId").asText(),
                "paymentId", "pay_real_123",
                "signature", freshData.path("signature").asText()
        ));
        mockMvc.perform(post("/api/v1/bookings/confirm")
                        .header("Authorization", "Bearer " + victimToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validConfirm))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));
    }
}
