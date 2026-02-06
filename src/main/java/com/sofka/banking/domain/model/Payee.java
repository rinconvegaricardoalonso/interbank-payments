package com.sofka.banking.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Payee {
    private String bankCode;
    private String accountType;
    private String accountNumber;
    private String documentType;
    private String documentNumber;
}
