package com.sofka.banking.domain.model;

import lombok.Data;

@Data
public class PaymentResponse {
    private String requestId;
    private String status;
}
