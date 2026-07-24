package com.forage.midas.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.forage.midas.service.TransactionService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserBalanceController.class)
class UserBalanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Test
    void getBalance_returnsUserBalanceJson() throws Exception {
        when(transactionService.getUserBalance(1L)).thenReturn(new BigDecimal("120.75"));

        mockMvc.perform(get("/users/1/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.balance").value(120.75));
    }

    @Test
    void getBalance_returnsNotFoundForMissingUser() throws Exception {
        when(transactionService.getUserBalance(99L)).thenThrow(new IllegalArgumentException("User not found"));

        mockMvc.perform(get("/users/99/balance"))
                .andExpect(status().isNotFound());
    }
}
