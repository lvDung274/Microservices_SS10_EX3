package com.example.inventoryservice.events;

import java.time.Instant;

public record OrderEvent(
        String orderId,
        Long medicineId,
        Integer quantity,
        Instant timestamp
) {
}
