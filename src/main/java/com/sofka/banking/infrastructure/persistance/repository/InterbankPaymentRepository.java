package com.sofka.banking.infrastructure.persistance.repository;

import com.sofka.banking.infrastructure.persistance.entity.InterbankPaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterbankPaymentRepository extends JpaRepository<InterbankPaymentEntity, Long> {
}
