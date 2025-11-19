package org.dinesh.inventory;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReverseInventory {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    @KafkaListener(topics = "reversed-inventory", groupId = "inventory-group")
    public void reverseInventory(String event) {
        try {
            InventoryEvent inventoryEvent = new ObjectMapper().readValue(event, InventoryEvent.class);
            Iterable<InventoryEntity> inventoryEntities = this.inventoryRepository.findByItem(inventoryEvent.getOrder().getItem());
            inventoryEntities.forEach(inventoryEntity -> {
                inventoryEntity.setQuantity(inventoryEntity.getQuantity() + inventoryEvent.getOrder().getQuantity());
                this.inventoryRepository.save(inventoryEntity);
            });

            //reverse Previous Task
            PaymentEvent paymentEvent = new PaymentEvent();
            paymentEvent.setOrder(inventoryEvent.getOrder());
            paymentEvent.setType("PAYMENT_REVERSED");
            this.kafkaTemplate.send("reversed-payments", paymentEvent);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
