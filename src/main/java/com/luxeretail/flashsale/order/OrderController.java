package com.luxeretail.flashsale.order;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Profile("order")
public class OrderController {

    private final OrderRepository orderRepo;
    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping
    public ResponseEntity<?> placeOrder(@RequestBody FlashOrder order) {
        // 1. Call Inventory Microservice (port 8082 externally / 8080 inside Docker network)
        String inventoryUrl = "http://inventory-service:8080/api/inventory/reserve?sku="
                + order.getSku() + "&quantity=" + order.getQuantity();
        Boolean reserved = restTemplate.postForObject(inventoryUrl, null, Boolean.class);

        if (reserved == null || !reserved) {
            return ResponseEntity.badRequest().body("Failed: Insufficient stock for SKU " + order.getSku());
        }

        order.setStatus("CONFIRMED");
        FlashOrder savedOrder = orderRepo.save(order);

        // 2. Call Payment Microservice (port 8084 externally / 8080 inside Docker network)
        String paymentUrl = "http://payment-service:8080/api/payments";
        Map<String, Object> paymentRequest = Map.of(
                "orderId", savedOrder.getId(),
                "amount", savedOrder.getTotalAmount()
        );
        restTemplate.postForObject(paymentUrl, paymentRequest, Object.class);

        // 3. Call Notification Microservice (port 8085 externally / 8080 inside Docker network)
        String notificationUrl = "http://notification-service:8080/api/notifications";
        Map<String, Object> notificationRequest = Map.of(
                "customerEmail", savedOrder.getCustomerEmail(),
                "orderId", savedOrder.getId(),
                "sku", savedOrder.getSku()
        );
        restTemplate.postForObject(notificationUrl, notificationRequest, Object.class);

        return ResponseEntity.ok(savedOrder);
    }

    @GetMapping
    public List<FlashOrder> getAllOrders() {
        return orderRepo.findAll();
    }
}