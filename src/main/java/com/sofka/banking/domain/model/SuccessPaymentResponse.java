package com.sofka.banking.domain.model;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class SuccessPaymentResponse {
    private String requestId;
    private String status;
    private String transactionId;
    private String processingState;
    private String message;
    private Instant receivedAt;
}
