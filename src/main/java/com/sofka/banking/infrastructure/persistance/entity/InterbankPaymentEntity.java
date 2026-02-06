package com.sofka.banking.infrastructure.persistance.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Builder
@Data
@Table(name="interbank-payment")
@Entity
public class InterbankPaymentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private String requestId;
    private String channel;
    private String idempotencyKey;
    private Instant receivedAt;

    private String transactionId;
    private float amount;
    private String currency;
    private String concept;
    private String scheduledDate;

    private String bankCodePayer;
    private String accountTypePayer;
    private String accountNumberPayer;
    private String documentTypePayer;
    private String documentNumberPayer;

    private String bankCodePayee;
    private String accountTypePayee;
    private String accountNumberPayee;
    private String documentTypePayee;
    private String documentNumberPayee;

    private String clearingSystem;
    private String priority;
    private Integer maxRetries;
    private Integer retryIntervalSeconds;
}
