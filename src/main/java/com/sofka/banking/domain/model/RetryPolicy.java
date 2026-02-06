package com.sofka.banking.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RetryPolicy {
    private Integer maxRetries;
    private Integer retryIntervalSeconds;
}
