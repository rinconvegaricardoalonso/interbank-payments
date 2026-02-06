package com.sofka.banking.infrastructure.exception;

import com.sofka.banking.domain.model.InternalErrorResponse;

public class BankExternalException extends RuntimeException {

    private final InternalErrorResponse internalErrorResponse;

    public BankExternalException(InternalErrorResponse internalErrorResponse) {
        super("Bank Unavailable");
        this.internalErrorResponse = internalErrorResponse;
    }

    public InternalErrorResponse getError() {
        return internalErrorResponse;
    }
}
