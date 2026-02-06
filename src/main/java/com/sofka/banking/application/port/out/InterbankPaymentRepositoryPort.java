package com.sofka.banking.application.port.out;

import com.sofka.banking.application.context.RequestContext;
import com.sofka.banking.domain.model.PaymentRequest;
import org.springframework.stereotype.Repository;

@Repository
public interface InterbankPaymentRepositoryPort {

    Long save(PaymentRequest paymentRequest, RequestContext bequestContext);

    void updateStatus(Long id, String status);
}
