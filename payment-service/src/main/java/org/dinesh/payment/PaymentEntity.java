package org.dinesh.payment;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Data
@Entity
public class PaymentEntity {
    @Id
    @GeneratedValue
    private long id;

    @Column
    private String mode;

    @Column
    private long orderId;

    @Column
    private double amount;

    @Column
    private String status;
}
