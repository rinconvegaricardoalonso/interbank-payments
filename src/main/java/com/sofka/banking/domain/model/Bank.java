package com.sofka.banking.domain.model;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class Bank {
    private String code;
    private String name;
    private String urlBank;
}
