package com.sofka.banking.domain.model;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ErrorsValidation {
    private String field;
    private String message;
}
