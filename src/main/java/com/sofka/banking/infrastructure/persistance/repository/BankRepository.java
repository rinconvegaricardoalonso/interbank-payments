package com.sofka.banking.infrastructure.persistance.repository;

import com.sofka.banking.infrastructure.persistance.entity.BankEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BankRepository extends JpaRepository<BankEntity, String> {
}
