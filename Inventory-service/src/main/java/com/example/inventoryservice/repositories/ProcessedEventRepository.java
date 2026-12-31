package com.example.inventoryservice.repositories;

import com.example.inventoryservice.entities.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, String> {

    @Modifying
    @Query(value = "INSERT INTO processed_events (order_id, processed_at) VALUES (:orderId, now()) "
            + "ON CONFLICT (order_id) DO NOTHING",
            nativeQuery = true)
    int markProcessed(@Param("orderId") String orderId);
}
