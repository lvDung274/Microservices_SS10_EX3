package com.example.inventoryservice.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "medicines")
@Getter
@NoArgsConstructor
public class Medicine {
    @Id
    private Long id;

    @Column(nullable = false)
    private Integer stock;
}
