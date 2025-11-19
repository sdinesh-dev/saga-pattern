package org.dinesh.shipment;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ShipmentController {

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private KafkaTemplate<String, InventoryEvent> kafkaTemplate;

    @KafkaListener(topics = "new-inventory", groupId = "inventory-group")
    public void shipOrder(String event) throws JsonProcessingException {
        ShipmentEntity shipmentEntity = new ShipmentEntity();
        InventoryEvent inventoryEvent = new ObjectMapper().readValue(event, InventoryEvent.class);
        CustomerOrder customerOrder = inventoryEvent.getOrder();
        try {
            if (customerOrder.getAddress() == null) {
                throw new Exception("Address Not Present");
            }
            shipmentEntity.setAddress(customerOrder.getAddress());
            shipmentEntity.setOrderId(customerOrder.getOrderId());
            shipmentEntity.setStatus("Success");
            this.shipmentRepository.save(shipmentEntity);

        } catch (Exception ex) {
            shipmentEntity.setOrderId(customerOrder.getOrderId());
            shipmentEntity.setStatus("Failed");
            this.shipmentRepository.save(shipmentEntity);

            InventoryEvent reverseInventoryEvent = new InventoryEvent();
            reverseInventoryEvent.setType("INVENTORY_REVERSED");
            reverseInventoryEvent.setOrder(customerOrder);
            System.out.println(customerOrder);
            this.kafkaTemplate.send("reversed-inventory",reverseInventoryEvent);
        }
    }

    @GetMapping("/shipment/status")
    public HttpStatus getStatus(){
        return HttpStatus.OK;
    }
}
