package com.example.inventoryservice.services;

import com.example.inventoryservice.events.OrderEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StockEventListener {
    private final InventoryService inventoryService;

    // groupId lấy từ spring.kafka.consumer.group-id; concurrency = số partition
    @KafkaListener(topics = "medicine-stock-events", concurrency = "3")
    public void onOrder(OrderEvent event) {
        inventoryService.deductStock(event);
    }
}
