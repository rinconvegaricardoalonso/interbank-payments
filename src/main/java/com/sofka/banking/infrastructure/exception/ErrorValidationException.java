package com.sofka.banking.infrastructure.exception;

import com.sofka.banking.domain.model.ErrorsValidation;
import lombok.Getter;

import java.util.List;

@Getter
public class ErrorValidationException extends RuntimeException {

    private final List<ErrorsValidation> errors;

    public ErrorValidationException(List<ErrorsValidation> errors) {
        super("Validation errors");
        this.errors = errors;
    }

}
