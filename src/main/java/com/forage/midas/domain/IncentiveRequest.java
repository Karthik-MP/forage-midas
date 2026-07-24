package com.forage.midas.domain;

import java.math.BigDecimal;

public record IncentiveRequest(Long senderId, Long recipientId, BigDecimal amount) {
}
