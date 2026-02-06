package com.sofka.banking.infrastructure.persistance.adaptor;

import com.sofka.banking.application.context.RequestContext;
import com.sofka.banking.application.port.out.InterbankPaymentRepositoryPort;
import com.sofka.banking.domain.model.PaymentRequest;
import com.sofka.banking.infrastructure.persistance.entity.InterbankPaymentEntity;
import com.sofka.banking.infrastructure.persistance.repository.InterbankPaymentRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class InterbankPaymentRepositoryAdapter implements InterbankPaymentRepositoryPort {

    private final InterbankPaymentRepository interbankPaymentRepository;

    @Override
    public Long save(PaymentRequest paymentRequest, RequestContext requestContext) {
       return interbankPaymentRepository.save(InterbankPaymentEntity.builder()
               .status("PENDING")
               .requestId(requestContext.getRequestId())
               .channel(requestContext.getChannel())
               .idempotencyKey(requestContext.getIdempotencyKey())
               .receivedAt(requestContext.getTimestamp())

               .transactionId(paymentRequest.getPayment().getTransactionId())
               .amount(paymentRequest.getPayment().getAmount())
               .currency(paymentRequest.getPayment().getCurrency())
               .concept(paymentRequest.getPayment().getConcept())
               .scheduledDate(paymentRequest.getPayment().getScheduledDate())

               .bankCodePayer(paymentRequest.getPayer().getBankCode())
               .accountTypePayer(paymentRequest.getPayer().getAccountType())
               .accountNumberPayer(paymentRequest.getPayer().getAccountNumber())
               .documentTypePayer(paymentRequest.getPayer().getDocumentType())
               .documentNumberPayer(paymentRequest.getPayer().getDocumentNumber())

               .bankCodePayee(paymentRequest.getPayee().getBankCode())
               .accountTypePayee(paymentRequest.getPayee().getAccountType())
               .accountNumberPayee(paymentRequest.getPayee().getAccountNumber())
               .documentTypePayee(paymentRequest.getPayee().getDocumentType())
               .documentNumberPayee(paymentRequest.getPayee().getDocumentNumber())

               .clearingSystem(paymentRequest.getRouting().getClearingSystem())
               .priority(paymentRequest.getRouting().getPriority())
               .maxRetries(paymentRequest.getRouting().getRetryPolicy().getMaxRetries())
               .retryIntervalSeconds(paymentRequest.getRouting().getRetryPolicy().getRetryIntervalSeconds())

               .build()).getId();
    }

    @Override
    public void updateStatus(Long id, String status) {
        Optional<InterbankPaymentEntity> interbankPaymentEntityOptional = interbankPaymentRepository.findById(id);

        if(interbankPaymentEntityOptional.isEmpty()) {
            log.error("Payment not found [{}]", id);
            return;
        }

        interbankPaymentEntityOptional.get().setStatus(status);

        interbankPaymentRepository.save(interbankPaymentEntityOptional.get());
    }
}
