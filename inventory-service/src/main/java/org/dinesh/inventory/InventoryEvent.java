package org.dinesh.inventory;

import lombok.Data;

@Data
public class InventoryEvent {
    private String type;
    private CustomerOrder order;
}
