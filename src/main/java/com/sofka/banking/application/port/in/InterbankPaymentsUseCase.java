package com.sofka.banking.application.port.in;

import com.sofka.banking.domain.model.PaymentRequest;
import com.sofka.banking.domain.model.SuccessPaymentResponse;
import com.sofka.banking.infrastructure.exception.ErrorValidationException;

public interface InterbankPaymentsUseCase {

    SuccessPaymentResponse processPayment(PaymentRequest paymentRequest) throws ErrorValidationException;
}
