package org.dinesh.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ReverseOrder {

    @Autowired
    private OrderRepository orderRepository;


    @KafkaListener(topics = "reversed-orders", groupId = "orders-group")
    public void reverseOrder(String event) {
        try {
            OrderEvent orderEvent = new ObjectMapper().readValue(event, OrderEvent.class);
            Optional<OrderEntity> orders = this.orderRepository.findById(orderEvent.getOrder().getOrderId());
            orders.ifPresent(order -> {
                order.setStatus("FAILED");
                this.orderRepository.save(order);
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
