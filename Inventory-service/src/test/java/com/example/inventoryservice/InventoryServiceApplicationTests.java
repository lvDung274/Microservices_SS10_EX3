package com.example.inventoryservice;

import com.example.inventoryservice.events.OrderEvent;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import org.springframework.kafka.test.context.EmbeddedKafka;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Kafka nhúng + PostgreSQL thật (cần có sẵn database inventory_service_db)
@SpringBootTest(properties = "eureka.client.enabled=false")
@EmbeddedKafka(partitions = 3, topics = "medicine-stock-events",
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class InventoryServiceApplicationTests {
    private static final long ID = 999_999L;

    @Autowired
    JdbcTemplate jdbc;

    @Value("${spring.kafka.bootstrap-servers}")
    String brokers;

    @Test
    void deductsStockOnceEvenWhenEventIsRedelivered() throws Exception {
        jdbc.update("INSERT INTO medicines (id, stock) VALUES (?, 10) "
                + "ON CONFLICT (id) DO UPDATE SET stock = 10", ID);

        var factory = new DefaultKafkaProducerFactory<String, Object>(
                Map.of(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, brokers,
                        "spring.json.type.mapping", "orderEvent:" + OrderEvent.class.getName()),
                new StringSerializer(), new JacksonJsonSerializer<>());
        var template = new KafkaTemplate<>(factory);
        var first = new OrderEvent(UUID.randomUUID().toString(), ID, 3, Instant.now());
        var tooMany = new OrderEvent(UUID.randomUUID().toString(), ID, 100, Instant.now());
        var last = new OrderEvent(UUID.randomUUID().toString(), ID, 2, Instant.now());
        try {
            // cùng key nên cùng partition, được xử lý đúng thứ tự
            for (var event : new OrderEvent[]{first, first, tooMany, last}) {
                template.send("medicine-stock-events", String.valueOf(ID), event).get();
            }
            var deadline = Instant.now().plus(Duration.ofSeconds(30));
            while (!processed(last) && Instant.now().isBefore(deadline)) {
                Thread.sleep(200);
            }
            // 10 - 3 (một lần) - 2 = 5; đơn 100 bị từ chối
            assertEquals(5, jdbc.queryForObject("SELECT stock FROM medicines WHERE id = ?", Integer.class, ID));
        } finally {
            factory.destroy();
            for (var event : new OrderEvent[]{first, tooMany, last}) {
                jdbc.update("DELETE FROM processed_events WHERE order_id = ?", event.orderId());
            }
            jdbc.update("DELETE FROM medicines WHERE id = ?", ID);
        }
    }

    private boolean processed(OrderEvent event) {
        return jdbc.queryForObject("SELECT count(*) FROM processed_events WHERE order_id = ?",
                Integer.class, event.orderId()) > 0;
    }
}
