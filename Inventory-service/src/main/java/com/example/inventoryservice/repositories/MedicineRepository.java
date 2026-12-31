package com.example.inventoryservice.repositories;

import com.example.inventoryservice.entities.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    @Modifying
    @Query(value = "UPDATE medicines SET stock = stock - :quantity WHERE id = :id AND stock >= :quantity",
            nativeQuery = true)
    int decreaseStock(@Param("id") Long id, @Param("quantity") int quantity);
}
