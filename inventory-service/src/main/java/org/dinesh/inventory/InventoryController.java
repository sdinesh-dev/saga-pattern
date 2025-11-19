package org.dinesh.inventory;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InventoryController {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private KafkaTemplate<String, InventoryEvent> kafkaInventoryTemplate;

    @Autowired
    private KafkaTemplate<String, PaymentEvent> kafkaPaymentTemplate;

    @KafkaListener(topics = "new-payments", groupId = "payments-group")
    public void updateInventory(String paymentEvent) throws Exception {
        InventoryEvent inventoryEvent = new InventoryEvent();
        PaymentEvent pEvent = new ObjectMapper().readValue(paymentEvent, PaymentEvent.class);
        CustomerOrder customerOrder = pEvent.getOrder();
        try {
            Iterable<InventoryEntity> inventoryEntities = this.inventoryRepository.findByItem(customerOrder.getItem());
            boolean exists = inventoryEntities.iterator().hasNext();

            if (!exists) {
                throw new Exception("Stock not Available");
            }

            inventoryEntities.forEach(in -> {
                in.setQuantity(in.getQuantity() - customerOrder.getQuantity());
                this.inventoryRepository.save(in);
            });

            inventoryEvent.setType("INVENTORY_UPDATED");
            inventoryEvent.setOrder(pEvent.getOrder());
            this.kafkaInventoryTemplate.send("new-inventory", inventoryEvent);

        } catch (Exception ex) {
            // reverse previous task
            PaymentEvent pe = new PaymentEvent();
            pe.setOrder(customerOrder);
            pe.setType("PAYMENT_REVERSED");
            this.kafkaPaymentTemplate.send("reversed-payments", pe);
        }
    }

    @PostMapping("/inventory")
    public void addInventory(@RequestBody Stock stock) {

        Iterable<InventoryEntity> inventoryEntities = this.inventoryRepository.findByItem(stock.getItem());
        if (inventoryEntities.iterator().hasNext()) {
            inventoryEntities.forEach(in -> {
                in.setQuantity(in.getQuantity() + stock.getQuantity());
                this.inventoryRepository.save(in);
            });
        } else {
            InventoryEntity inventoryEntity = new InventoryEntity();
            inventoryEntity.setItem(stock.getItem());
            inventoryEntity.setQuantity(stock.getQuantity());
            this.inventoryRepository.save(inventoryEntity);
        }
    }

    @GetMapping("/inventory/status")
    public HttpStatus getStatus() {
        return HttpStatus.OK;
    }

}
