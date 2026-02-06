package com.sofka.banking.infrastructure.controller;

import com.sofka.banking.application.port.in.InterbankPaymentsUseCase;
import com.sofka.banking.domain.model.PaymentRequest;
import com.sofka.banking.domain.model.SuccessPaymentResponse;
import com.sofka.banking.infrastructure.exception.ErrorValidationException;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/interbank-payments")
@AllArgsConstructor
public class InterbankPaymentsController {

    private final InterbankPaymentsUseCase interbankPaymentsUseCase;

    @PostMapping
    public ResponseEntity<SuccessPaymentResponse> processTransfer(
            @Parameter(
                    name = "X-Request-Id",
                    description = "Identificador único de la solicitud",
                    required = true,
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            @RequestHeader("X-Request-Id") String requestId,

            @Parameter(
                    name = "X-Timestamp",
                    description = "Timestamp ISO-8601 UTC",
                    required = true,
                    example = "2026-02-06T15:30:00Z"
            )
            @RequestHeader("X-Timestamp") String timestamp,

            @Parameter(
                    name = "X-Channel",
                    description = "Canal de origen",
                    required = true,
                    example = "API"
            )
            @RequestHeader("X-Channel") String channel,

            @Parameter(
                    name = "Idempotency-Key",
                    description = "Clave de idempotencia",
                    required = true,
                    example = "b9c7f1d2-1b7d-4c2b-9b0c-0a2f5c9f8d12"
            )
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody PaymentRequest paymentRequest) throws ErrorValidationException {
        return ResponseEntity.ok(interbankPaymentsUseCase.processPayment(paymentRequest));
    }
}
