package com.forage.midas.domain;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record TransactionMessage(
        @NotNull Long senderId,
        @NotNull Long recipientId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount
) {
}
