package com.sofka.banking.infrastructure.filter;

import com.sofka.banking.application.context.RequestContext;
import com.sofka.banking.application.context.RequestContextHolder;
import com.sofka.banking.domain.model.ErrorsValidation;
import com.sofka.banking.infrastructure.exception.ErrorValidationException;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class RequestFilter extends OncePerRequestFilter {

    private static final Set<String> VALID_CHANNELS =  Set.of("API", "BATCH", "MOBILE");
    private static final long MAX_TIME_SKEW_SECONDS = 300;
    private static final List<String> EXCLUDED_PATHS = List.of(
            "/v3/api-docs",
            "/v3/api-docs/",
            "/swagger-ui",
            "/swagger-ui/",
            "/swagger-ui.html"
    );
    private final HandlerExceptionResolver resolver;

    public RequestFilter(
            @Qualifier("handlerExceptionResolver")
            HandlerExceptionResolver resolver
    ) {
        this.resolver = resolver;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return EXCLUDED_PATHS.stream().anyMatch(path::startsWith);
    }

    @Override
    public void doFilterInternal(
            HttpServletRequest httpRequest,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws IOException, ServletException {
        try {
            List<ErrorsValidation> errors = new ArrayList<>();


            String requestId = httpRequest.getHeader("X-Request-Id");
            String timestamp = httpRequest.getHeader("X-Timestamp");
            String channel = httpRequest.getHeader("X-Channel");
            String idempotencyKey = httpRequest.getHeader("Idempotency-Key");

            if (requestId == null)
                errors.add(buildError("X-Request-Id", "Header not found"));

            if (timestamp == null)
                errors.add(buildError("X-Timestamp", "Header not found"));
            else
                validateTimestamp(timestamp, errors);

            if (channel == null)
                errors.add(buildError("X-Channel", "Header not found"));
            else if (!VALID_CHANNELS.contains(channel))
                errors.add(buildError("X-Channel", "channel not allowed"));

            if (idempotencyKey == null)
                errors.add(buildError("Idempotency-Key", "Header not found"));

            if (!errors.isEmpty()) {
                throw new ErrorValidationException(errors);
            }

            httpRequest.setAttribute("requestId", requestId);
            httpRequest.setAttribute("channel", channel);
            httpRequest.setAttribute("timestamp", timestamp);
            httpRequest.setAttribute("idempotencyKey", idempotencyKey);

            Instant ts = Instant.parse(timestamp);

            RequestContext context =
                    new RequestContext(
                            requestId,
                            channel,
                            idempotencyKey,
                            ts
                    );

            RequestContextHolder.set(context);


            filterChain.doFilter(httpRequest, response);
        } catch (ErrorValidationException ex) {
            resolver.resolveException(httpRequest, response, null, ex);
        } finally {
            RequestContextHolder.clear();
        }
    }

    private ErrorsValidation buildError(String field, String message) {
        return ErrorsValidation.builder()
                .field(field)
                .message(message)
                .build();
    }

    private void validateTimestamp(
            String timestamp,
            List<ErrorsValidation> errors
    ) {
        try {
            Instant requestTime = Instant.parse(timestamp);
            long diff = Math.abs(
                    Instant.now().getEpochSecond()
                            - requestTime.getEpochSecond()
            );

            if (diff > MAX_TIME_SKEW_SECONDS) {
                errors.add(buildError(
                        "X-Timestamp",
                        "Timestamp outside window allowed"
                ));
            }
        } catch (DateTimeParseException e) {
            errors.add(buildError(
                    "X-Timestamp",
                    "Invalid format (ISO-8601 UTC)"
            ));
        }
    }
}
