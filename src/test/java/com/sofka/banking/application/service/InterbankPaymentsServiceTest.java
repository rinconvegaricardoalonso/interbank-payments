package com.sofka.banking.application.service;

import com.sofka.banking.application.context.RequestContext;
import com.sofka.banking.application.context.RequestContextHolder;
import com.sofka.banking.application.port.out.BankClientPort;
import com.sofka.banking.application.port.out.BankRepositoryPort;
import com.sofka.banking.application.port.out.InterbankPaymentRepositoryPort;
import com.sofka.banking.domain.model.*;
import com.sofka.banking.infrastructure.exception.BankExternalException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InterbankPaymentsServiceTest {

    @Mock
    private BankClientPort bankClientPort;

    @Mock
    private BankRepositoryPort bankRepositoryPort;

    @Mock
    private InterbankPaymentRepositoryPort repositoryPort;

    @InjectMocks
    private InterbankPaymentsService service;

    private PaymentRequest request;

    @BeforeEach
    void setup() {
        RequestContext context =
                new RequestContext(
                        "req-1",
                        "API",
                        "idem-1",
                        Instant.now()
                );

        RequestContextHolder.set(context);

        Payment payment = new Payment("1234-3453-8765-2345", 10000, "COP", "Payment provider", "2026-02-05");
        Payer payer = new Payer("001", "AHORROS", "123456789", "CC", "1234567890");
        Payee payee = new Payee("052", "CORRIENTE", "987654321", "NIT", "900123456");
        Routing routing = new Routing("ACH_COLOMBIA", "NORMAL", new RetryPolicy(3, 5));

        request = new PaymentRequest(payment, payer, payee, routing);
    }

    @Test
    void shouldProcessPaymentSuccessfully() {
        BankPaymentResult result = new BankPaymentResult("454543f-shj6787-df3432-d24df", "ACEPTED", "052", "Payment successfull", Instant.now());

        when(bankRepositoryPort.existsById("001")).thenReturn(true);
        when(bankRepositoryPort.existsById("052")).thenReturn(true);
        when(bankRepositoryPort.findById("052")).thenReturn(mock(Bank.class));
        when(bankClientPort.sendPayment(any(), any(), any(), any())).thenReturn(result);

        SuccessPaymentResponse response = service.processPayment(request);

        assertNotNull(response);
        verify(bankClientPort).sendPayment(any(), any(), any(), any());
        verify(repositoryPort).save(any(), any());
    }

    @Test
    void shouldPropagateBankExternalException() {
        InternalErrorResponse internalErrorResponse = new InternalErrorResponse();
        internalErrorResponse.setRequestId("459895fd-4356dfdf-656scdc-897jgfb");
        internalErrorResponse.setErrorCode("ERROR");
        internalErrorResponse.setStatus("REJECTED");
        internalErrorResponse.setMessage("The destination bank is not configured correctly");

        //BankPaymentResult result = new BankPaymentResult("454543f-shj6787-df3432-d24df", "ACEPTED", "052", "Payment successfull", Instant.now());

        when(bankRepositoryPort.existsById("001")).thenReturn(true);
        when(bankRepositoryPort.existsById("052")).thenReturn(true);
        when(bankRepositoryPort.findById("052")).thenReturn(mock(Bank.class));

        when(bankClientPort.sendPayment(any(), any(), any(), any()))
                .thenThrow(new BankExternalException(
                        internalErrorResponse
                ));

        assertThrows(
                BankExternalException.class,
                () -> service.processPayment(request)
        );
    }
}
