package com.luxeretail.flashsale.order;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Profile("order")
public class OrderController {

    private final OrderRepository orderRepo;
    private final RestClient restClient = RestClient.create();

    @PostMapping
    public ResponseEntity<?> placeOrder(@RequestBody FlashOrder order) {
        // 1. Call Inventory Microservice (port 8082 externally / 8080 inside Docker network)
        String inventoryUrl = "http://inventory-service:8080/api/inventory/reserve?sku="
                + order.getSku() + "&quantity=" + order.getQuantity();
        Boolean reserved = restClient.post()
                .uri(inventoryUrl)
                .retrieve()
                .body(Boolean.class);

        if (reserved == null || !reserved) {
            return ResponseEntity.badRequest().body("Failed: Insufficient stock for SKU " + order.getSku());
        }

        order.setStatus("CONFIRMED");
        FlashOrder savedOrder = orderRepo.save(order);

        // 2. Call Payment Microservice (port 8084 externally / 8080 inside Docker network)
        Map<String, Object> paymentRequest = Map.of(
                "orderId", savedOrder.getId(),
                "amount", savedOrder.getTotalAmount()
        );
        restClient.post()
                .uri("http://payment-service:8080/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(paymentRequest)
                .retrieve()
                .toBodilessEntity();

        // 3. Call Notification Microservice (port 8085 externally / 8080 inside Docker network)
        Map<String, Object> notificationRequest = Map.of(
                "customerEmail", savedOrder.getCustomerEmail(),
                "orderId", savedOrder.getId(),
                "sku", savedOrder.getSku()
        );
        restClient.post()
                .uri("http://notification-service:8080/api/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .body(notificationRequest)
                .retrieve()
                .toBodilessEntity();

        return ResponseEntity.ok(savedOrder);
    }

    @GetMapping
    public List<FlashOrder> getAllOrders() {
        return orderRepo.findAll();
    }
}