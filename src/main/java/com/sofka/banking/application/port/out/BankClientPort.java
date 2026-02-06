package com.sofka.banking.application.port.out;

import com.sofka.banking.domain.model.BankPaymentResult;
import com.sofka.banking.domain.model.PaymentOrder;

public interface BankClientPort {
    BankPaymentResult sendPayment(PaymentOrder paymentOrder, String url, Integer maxRetries, Integer retryIntervalSeconds);
}
