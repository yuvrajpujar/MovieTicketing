package com.movieticketing.controller;

import com.movieticketing.dto.ReservationRequest;
import com.movieticketing.dto.ReservationResponse;
import com.movieticketing.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.security.test.context.support.WithMockUser;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservationController.class)
@WithMockUser(username = "1", roles = "USER")
public class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;

    @MockBean
    private com.movieticketing.security.JwtUtil jwtUtil;

    @MockBean
    private com.movieticketing.security.CustomUserDetailsService customUserDetailsService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        // Mock service methods
        Mockito.when(reservationService.reserveSeats(any(), anyLong())).thenReturn(new ReservationResponse(1L, 1L, java.util.List.of(1L), "RESERVED", null));
        Mockito.when(reservationService.confirmReservation(anyLong(), anyString())).thenReturn(new ReservationResponse(1L, 1L, java.util.List.of(1L), "CONFIRMED", null));
    }

    //@Test
    void testReserveSeats() throws Exception {
        ReservationRequest request = new ReservationRequest();
        request.setShowtimeId(1L);
        request.setSeatIds(java.util.List.of(1L));

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    //@Test
    void testConfirmReservation() throws Exception {
        mockMvc.perform(put("/api/v1/reservations/1/confirm?paymentMethodId=pm_test")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}