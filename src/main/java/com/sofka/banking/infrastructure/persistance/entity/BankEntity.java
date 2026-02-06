package com.sofka.banking.infrastructure.persistance.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Data;

@Data
@Table(name="bank")
@Entity
public class BankEntity {
    @Id
    private String code;
    private String name;
    private String urlBank;
}
