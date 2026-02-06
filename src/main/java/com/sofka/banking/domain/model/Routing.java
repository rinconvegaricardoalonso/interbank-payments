package com.sofka.banking.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Routing {
    private String clearingSystem;
    private String priority;
    private RetryPolicy retryPolicy;
}

