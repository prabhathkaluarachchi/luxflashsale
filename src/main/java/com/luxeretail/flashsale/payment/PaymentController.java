package com.luxeretail.flashsale.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResponseEntity<PaymentTransaction> processPayment(@RequestBody PaymentTransaction payment) {
        if (payment.getStatus() == null || payment.getStatus().isBlank()) {
            payment.setStatus("PAID");
        }
        PaymentTransaction savedPayment = repo.save(payment);
        return ResponseEntity.ok(savedPayment);
    }
}