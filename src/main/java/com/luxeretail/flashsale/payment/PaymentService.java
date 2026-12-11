package com.luxeretail.flashsale.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository repo;

    public PaymentTransaction processPayment(Long orderId, Double amount) {
        PaymentTransaction tx = new PaymentTransaction();
        tx.setOrderId(orderId);
        tx.setAmount(amount);
        tx.setStatus("PAID");
        return repo.save(tx);
    }
}