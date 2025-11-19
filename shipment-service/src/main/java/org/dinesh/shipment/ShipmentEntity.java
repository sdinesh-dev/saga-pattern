package org.dinesh.shipment;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Data
@Entity
public class ShipmentEntity {

    @Id
    @GeneratedValue
    private long id;
    @Column
    private String address;
    @Column
    private String status;
    @Column
    private long orderId;

}
