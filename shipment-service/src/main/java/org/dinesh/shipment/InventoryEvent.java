package org.dinesh.shipment;

import lombok.Data;

@Data
public class InventoryEvent {
    private String type;
    private CustomerOrder order;
}
