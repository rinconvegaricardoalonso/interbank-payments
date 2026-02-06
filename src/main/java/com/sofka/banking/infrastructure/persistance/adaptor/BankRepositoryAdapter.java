package com.sofka.banking.infrastructure.persistance.adaptor;

import com.sofka.banking.application.port.out.BankRepositoryPort;
import com.sofka.banking.domain.model.Bank;
import com.sofka.banking.infrastructure.persistance.entity.BankEntity;
import com.sofka.banking.infrastructure.persistance.repository.BankRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@AllArgsConstructor
public class BankRepositoryAdapter implements BankRepositoryPort {

    private final BankRepository bankRepository;

    @Override
    public boolean existsById(String codeBank) {
        return bankRepository.existsById(codeBank);
    }

    @Override
    public Bank findById(String codeBank) {
        Optional<BankEntity> bank = bankRepository.findById(codeBank);

        return bank.map(this::toDomain).orElse(null);

    }

    private Bank toDomain(BankEntity bankEntity) {
        return Bank.builder()
                .code(bankEntity.getCode())
                .name(bankEntity.getName())
                .urlBank(bankEntity.getUrlBank())
                .build();
    }
}
