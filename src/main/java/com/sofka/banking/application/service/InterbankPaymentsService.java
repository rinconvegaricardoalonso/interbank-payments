package com.sofka.banking.application.service;

import com.sofka.banking.application.context.RequestContext;
import com.sofka.banking.application.context.RequestContextHolder;
import com.sofka.banking.application.port.in.InterbankPaymentsUseCase;
import com.sofka.banking.application.port.out.BankClientPort;
import com.sofka.banking.application.port.out.BankRepositoryPort;
import com.sofka.banking.application.port.out.InterbankPaymentRepositoryPort;
import com.sofka.banking.domain.model.*;
import com.sofka.banking.infrastructure.exception.BankExternalException;
import com.sofka.banking.infrastructure.exception.ErrorValidationException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class InterbankPaymentsService implements InterbankPaymentsUseCase {

    private final InterbankPaymentRepositoryPort interbankPaymentRepositoryPort;
    private final BankRepositoryPort bankRepositoryPort;
    private final BankClientPort bankClientPort;

    @Override
    public SuccessPaymentResponse processPayment(PaymentRequest paymentRequest) throws ErrorValidationException, BankExternalException {
        // getting headers
        RequestContext ctx = RequestContextHolder.get();
        log.info("Initial validation for payment with ID {}", ctx.getRequestId());

        // validate initials fields
        List<ErrorsValidation> errors = new ArrayList<>();

        validateInitialsFields(paymentRequest, errors);

        if(!errors.isEmpty()) {
            throw new ErrorValidationException(errors);
        }

        // consulting url bank
        Bank bank = bankRepositoryPort.findById(paymentRequest.getPayee().getBankCode());

        if(bank == null) {
            InternalErrorResponse internalErrorResponse = new InternalErrorResponse();
            internalErrorResponse.setRequestId(ctx.getRequestId());
            internalErrorResponse.setErrorCode("ERROR");
            internalErrorResponse.setStatus("REJECTED");
            internalErrorResponse.setMessage("The destination bank is not configured correctly");

            throw new BankExternalException(internalErrorResponse);
        }

        String url = bank.getUrlBank();

        // save payment request
        Long ID = interbankPaymentRepositoryPort.save(paymentRequest, ctx);
        String STATUS = "ACCEPTED";
        // call external bank
        try {
            BankPaymentResult bankPaymentResult = bankClientPort.sendPayment(
                    PaymentOrder.builder()
                            .payment(paymentRequest.getPayment())
                            .payer(paymentRequest.getPayer())
                            .payee(paymentRequest.getPayee())
                            .build(),
                    url,
                    paymentRequest.getRouting().getRetryPolicy().getMaxRetries(),
                    paymentRequest.getRouting().getRetryPolicy().getRetryIntervalSeconds());

            if(bankPaymentResult.getStatus().equals("REJECTED")) {
                InternalErrorResponse internalErrorResponse = new InternalErrorResponse();
                internalErrorResponse.setRequestId(ctx.getRequestId());
                internalErrorResponse.setErrorCode("ERROR");
                internalErrorResponse.setStatus("REJECTED");
                internalErrorResponse.setMessage(bankPaymentResult.getBankMessage());

                throw new BankExternalException(internalErrorResponse);
            }

            STATUS = bankPaymentResult.getStatus();

            // return response
            return SuccessPaymentResponse.builder()
                    .requestId(ctx.getRequestId())
                    .status(bankPaymentResult.getStatus())
                    .transactionId(paymentRequest.getPayment().getTransactionId())
                    .processingState(bankPaymentResult.getStatus().equals("PENDING") ? "QUEUED" : "FINALIZED")
                    .message(!bankPaymentResult.getBankMessage().isEmpty() ? bankPaymentResult.getBankMessage() : "The transaction was received and is in process")
                    .receivedAt(ctx.getTimestamp()).build();
        } catch (BankExternalException ex) {
            STATUS = ex.getError().getStatus();

            throw new BankExternalException(ex.getError());
        } finally {
            interbankPaymentRepositoryPort.updateStatus(ID, STATUS);
        }
    }

    private void validateInitialsFields(PaymentRequest paymentRequest, List<ErrorsValidation> errors) {
        validatePayment(paymentRequest.getPayment(), errors);
        validatePayer(paymentRequest.getPayer(), errors);
        validatePayee(paymentRequest.getPayee(), errors);
        validateRouting(paymentRequest.getRouting(), errors);
    }

    private void validatePayment(Payment payment, List<ErrorsValidation> errors) {
        if(payment.getAmount() <= 0) {
            errors.add(buildError("payment.amount", "The amount must be greater than zero"));
        }

        if(!payment.getCurrency().equals("COP")) {
            errors.add(buildError("payment.currency", "Currency not available for payment"));
        }
    }

    private void validatePayer(Payer payer, List<ErrorsValidation> errors) {
        if(!bankRepositoryPort.existsById(payer.getBankCode())) {
            errors.add(buildError("payer.bankCode", "The bank code is not valid"));
        }
    }

    private void validatePayee(Payee payee, List<ErrorsValidation> errors) {
        if(!bankRepositoryPort.existsById(payee.getBankCode())) {
            errors.add(buildError("payee.bankCode", "The bank code is not valid"));
        }
    }

    private void validateRouting(Routing routing, List<ErrorsValidation> errors) {
        if(!routing.getPriority().equals("NORMAL") && !routing.getPriority().equals("HIGH")) {
            errors.add(buildError("routing.priority", "Priority incorrect"));
        }
    }

    private ErrorsValidation buildError(String field, String message) {
        return ErrorsValidation.builder()
                .field(field)
                .message(message)
                .build();
    }
}
