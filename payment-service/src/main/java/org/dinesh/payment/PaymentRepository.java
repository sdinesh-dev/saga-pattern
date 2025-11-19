package org.dinesh.payment;

import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface PaymentRepository  extends CrudRepository<PaymentEntity, Long> {

    public List<PaymentEntity> findByOrderId(long orderId);
}
