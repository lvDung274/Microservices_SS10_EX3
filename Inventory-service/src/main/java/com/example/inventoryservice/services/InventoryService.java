package com.example.inventoryservice.services;

import com.example.inventoryservice.events.OrderEvent;
import com.example.inventoryservice.repositories.MedicineRepository;
import com.example.inventoryservice.repositories.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {
    private final MedicineRepository medicineRepository;
    private final ProcessedEventRepository processedEventRepository;

    // đánh dấu và trừ kho cùng 1 transaction: lỗi giữa chừng thì rollback cả hai
    @Transactional
    public void deductStock(OrderEvent event) {
        // quantity <= 0 sẽ làm tăng kho
        if (event.orderId() == null || event.medicineId() == null
                || event.quantity() == null || event.quantity() <= 0) {
            log.warn("Bỏ qua event không hợp lệ: {}", event);
            return;
        }
        if (processedEventRepository.markProcessed(event.orderId()) == 0) {
            log.info("Bỏ qua event trùng, orderId={}", event.orderId());
            return;
        }
        if (medicineRepository.decreaseStock(event.medicineId(), event.quantity()) == 0) {
            log.warn("Không trừ được kho (không có thuốc hoặc không đủ hàng): {}", event);
            return;
        }
        log.info("Đã trừ kho: orderId={}, medicineId={}, quantity={}",
                event.orderId(), event.medicineId(), event.quantity());
    }
}
