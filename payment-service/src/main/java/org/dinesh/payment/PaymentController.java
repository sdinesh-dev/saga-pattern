package org.dinesh.payment;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private KafkaTemplate<String, OrderEvent> kafkaOrderTemplate;

    @Autowired
    private KafkaTemplate<String, PaymentEvent> kafkaPaymentTemplate;

    @KafkaListener(topics = "new-orders", groupId = "orders-group")
    public void processPayment(String event) throws JsonMappingException, JsonProcessingException {
        System.out.println("Received Order Event:" + event);
        OrderEvent orderEvent = new ObjectMapper().readValue(event, OrderEvent.class);
        CustomerOrder order = orderEvent.getOrder();

        PaymentEntity payment = new PaymentEntity();

        try {
            payment.setOrderId(order.getOrderId());
            payment.setAmount(order.getAmount());
            payment.setMode(order.getPaymentMode());
            payment.setStatus("SUCCESS");
            this.paymentRepository.save(payment);

            PaymentEvent paymentEvent = new PaymentEvent();
            paymentEvent.setOrder(orderEvent.getOrder());
            paymentEvent.setType("PAYMENT_CREATED");
            this.kafkaPaymentTemplate.send("new-payments", paymentEvent);
        } catch (Exception ex) {
            payment.setOrderId(order.getOrderId());
            payment.setStatus("FAILED");
            this.paymentRepository.save(payment);

            OrderEvent orderEvent1 = new OrderEvent();
            orderEvent1.setOrder(order);
            orderEvent1.setType("ORDER_REVERSED");
            this.kafkaOrderTemplate.send("reverse-orders", orderEvent1);

            ex.printStackTrace();
        }
    }

    @GetMapping("/payment/status")
    public HttpStatus getStatus(){
        return HttpStatus.OK;
    }
}
