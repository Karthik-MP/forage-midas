package com.forage.midas.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions")
public class TransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long senderId;

    @Column(nullable = false)
    private Long recipientId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal incentiveAmount;

    @Column(nullable = false)
    private Instant processedAt;

    protected TransactionEntity() {
    }

    public TransactionEntity(Long senderId, Long recipientId, BigDecimal amount, BigDecimal incentiveAmount, Instant processedAt) {
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.amount = amount;
        this.incentiveAmount = incentiveAmount;
        this.processedAt = processedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getSenderId() {
        return senderId;
    }

    public Long getRecipientId() {
        return recipientId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getIncentiveAmount() {
        return incentiveAmount;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }
}
