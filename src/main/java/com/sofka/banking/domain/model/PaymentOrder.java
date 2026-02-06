package com.sofka.banking.domain.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentOrder {
    private Payment payment;
    private Payer payer;
    private Payee payee;
}
