package org.dinesh.order;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity
@Data
public class OrderEntity {

    @Id
    @GeneratedValue
    private long id;
    @Column
    private String item;
    @Column
    private int quantity;
    @Column
    private double amount;
    @Column
    private String status;
}
