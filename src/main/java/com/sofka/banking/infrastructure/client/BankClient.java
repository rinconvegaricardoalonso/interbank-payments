package com.sofka.banking.infrastructure.client;

import com.sofka.banking.application.context.RequestContext;
import com.sofka.banking.application.context.RequestContextHolder;
import com.sofka.banking.domain.model.BankPaymentResult;
import com.sofka.banking.domain.model.InternalErrorResponse;
import com.sofka.banking.domain.model.PaymentOrder;
import com.sofka.banking.infrastructure.exception.BankExternalException;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.UUID;

@Service
@AllArgsConstructor
public class BankClient {

    private final WebClient webClient;

    public BankPaymentResult sendPayment(PaymentOrder paymentOrder, String url, Integer maxRetries, Integer retryIntervalSeconds) {
        RequestContext ctx = RequestContextHolder.get();

        String correlationId = UUID.randomUUID().toString();

        return webClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .headers(h -> buildHeaders(h, ctx, correlationId, paymentOrder.getPayer().getBankCode(), paymentOrder.getPayee().getBankCode()))
                .bodyValue(paymentOrder)
                .retrieve()
                .onStatus(
                        status -> status.is5xxServerError() || status.is4xxClientError(),
                        response -> {
                            InternalErrorResponse internalErrorResponse = new InternalErrorResponse();
                            internalErrorResponse.setRequestId(ctx.getRequestId());
                            internalErrorResponse.setErrorCode("ERROR");
                            internalErrorResponse.setStatus("INTERNAL_ERROR");
                            internalErrorResponse.setMessage("Error consuming bank service");

                            throw new BankExternalException(internalErrorResponse);
                        }
                )
                .bodyToMono(BankPaymentResult.class)
                .retryWhen( Retry.fixedDelay(maxRetries, Duration.ofSeconds(retryIntervalSeconds))
                        .filter(throwable -> throwable instanceof WebClientRequestException))
                .block();
    }

    private void buildHeaders(
            HttpHeaders headers,
            RequestContext ctx,
            String correlationId,
            String sourceBank,
            String targetBank) {
        headers.add("X-Request-Id", ctx.getRequestId());
        headers.add("X-Correlation-Id", correlationId);
        headers.add("X-Timestamp", ctx.getTimestamp().toString());
        headers.add("X-Source-Bank", sourceBank);
        headers.add("X-Target-Bank", targetBank);
        headers.add("X-Signature", "HMAC-SIGNATURE"); // aquí va la firma HMAC
    }
}
