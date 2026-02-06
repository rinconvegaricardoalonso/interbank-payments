package com.sofka.banking.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class PaymentRequest {
    private Payment payment;
    private Payer payer;
    private Payee payee;
    private Routing routing;
}
