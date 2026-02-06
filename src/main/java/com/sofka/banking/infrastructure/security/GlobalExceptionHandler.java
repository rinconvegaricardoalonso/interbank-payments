package com.sofka.banking.infrastructure.security;

import com.sofka.banking.domain.model.InternalErrorResponse;
import com.sofka.banking.domain.model.PaymentValidationErrorResponse;
import com.sofka.banking.infrastructure.exception.BankExternalException;
import com.sofka.banking.infrastructure.exception.ErrorValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ErrorValidationException.class)
    public ResponseEntity<PaymentValidationErrorResponse> handleValidationException(
            ErrorValidationException ex,
            HttpServletRequest request) {

        String requestId = request.getHeader("X-Request-Id");

        PaymentValidationErrorResponse response =
                new PaymentValidationErrorResponse(
                        requestId,
                        "REJECTED",
                        "VALIDATION_ERROR",
                        ex.getErrors()
                );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(BankExternalException.class)
    public ResponseEntity<InternalErrorResponse> handleBankExternalException(
            BankExternalException ex) {

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ex.getError());
    }
}

