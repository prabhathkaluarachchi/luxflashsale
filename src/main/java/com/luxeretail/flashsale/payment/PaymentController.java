package com.luxeretail.flashsale.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentRepository repo;

    @GetMapping
    public List<PaymentTransaction> getAllPayments() {
        return repo.findAll();
    }
}