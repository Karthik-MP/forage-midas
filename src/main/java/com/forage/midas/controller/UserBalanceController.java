package com.forage.midas.controller;

import com.forage.midas.service.TransactionService;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/users")
public class UserBalanceController {

    private final TransactionService transactionService;

    public UserBalanceController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/{userId}/balance")
    public Map<String, Object> getBalance(@PathVariable Long userId) {
        try {
            BigDecimal balance = transactionService.getUserBalance(userId);
            return Map.of("userId", userId, "balance", balance);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found", exception);
        }
    }
}
