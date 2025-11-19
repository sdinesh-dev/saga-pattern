package org.dinesh.inventory;

import lombok.Data;

@Data
public class PaymentEvent {
    private String type;
    private CustomerOrder order;
}
