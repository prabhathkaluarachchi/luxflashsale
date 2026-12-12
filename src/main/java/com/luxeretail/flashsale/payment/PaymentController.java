package com.luxeretail.flashsale.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Profile("payment")
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentRepository repo;

    @GetMapping
    public List<PaymentTransaction> getAllPayments() {
        return repo.findAll();
    }

    @PostMapping
    public ResponseEntity<PaymentTransaction> processPayment(@RequestBody Map<String, Object> payload) {
        PaymentTransaction payment = new PaymentTransaction();
        if (payload.get("orderId") != null) {
            payment.setOrderId(Long.valueOf(payload.get("orderId").toString()));
        }
        if (payload.get("amount") != null) {
            payment.setAmount(Double.valueOf(payload.get("amount").toString()));
        }
        Object status = payload.get("status");
        payment.setStatus(status != null && !status.toString().isBlank() ? status.toString() : "PAID");

        PaymentTransaction savedPayment = repo.save(payment);
        return ResponseEntity.ok(savedPayment);
    }
}
