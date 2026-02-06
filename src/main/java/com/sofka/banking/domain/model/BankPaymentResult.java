package com.sofka.banking.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class BankPaymentResult {
    private String bankTransactionId;
    private String status;     // ACCEPTED, REJECTED, PENDING
    private String bankCode;
    private String bankMessage;
    private Instant receivedAt;
}
