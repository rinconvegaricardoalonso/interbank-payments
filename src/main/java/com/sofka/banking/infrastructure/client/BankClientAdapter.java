package com.sofka.banking.infrastructure.client;

import com.sofka.banking.application.port.out.BankClientPort;
import com.sofka.banking.domain.model.BankPaymentResult;
import com.sofka.banking.domain.model.PaymentOrder;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class BankClientAdapter implements BankClientPort {

    private final BankClient bankClient;

    @Override
    public BankPaymentResult sendPayment(PaymentOrder paymentOrder, String url, Integer maxRetries, Integer retryIntervalSeconds) {
        return bankClient.sendPayment(paymentOrder, url, maxRetries, retryIntervalSeconds);
    }
}
