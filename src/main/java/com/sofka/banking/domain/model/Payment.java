package com.sofka.banking.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Payment {
    private String transactionId;
    private float amount;
    private String currency;
    private String concept;
    private String scheduledDate;
}
