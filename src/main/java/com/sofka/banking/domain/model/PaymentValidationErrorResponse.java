package com.sofka.banking.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
public class PaymentValidationErrorResponse {
    private String requestId;
    private String status;
    private String errorCode;
    private List<ErrorsValidation> errors;
}
