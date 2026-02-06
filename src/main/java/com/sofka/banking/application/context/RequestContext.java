package com.sofka.banking.application.context;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class RequestContext {
    private final String requestId;
    private final String channel;
    private final String idempotencyKey;
    private final Instant timestamp;
}
