package com.sofka.banking.application.port.out;

import com.sofka.banking.domain.model.Bank;

public interface BankRepositoryPort {

    boolean existsById(String codeBank);

    Bank findById(String codeBank);
}
