package com.sofka.banking.domain.model;

import lombok.Data;

@Data
public class InternalErrorResponse {
    private String requestId;
    private String status;
    private String errorCode;
    private String message;
}
