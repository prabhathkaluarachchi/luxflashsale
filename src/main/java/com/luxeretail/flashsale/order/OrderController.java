package com.luxeretail.flashsale.order;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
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
    public ResponseEntity<?> placeOrder(@RequestBody Map<String, Object> payload) {
        FlashOrder order = new FlashOrder();
        if (payload.get("sku") != null) {
            order.setSku(payload.get("sku").toString());
        }
        if (payload.get("quantity") != null) {
            order.setQuantity(Integer.parseInt(payload.get("quantity").toString()));
        }
        if (payload.get("totalAmount") != null) {
            order.setTotalAmount(Double.valueOf(payload.get("totalAmount").toString()));
        }
        if (payload.get("customerEmail") != null) {
            order.setCustomerEmail(payload.get("customerEmail").toString());
        }

        // 1. Call Inventory Microservice (/api/inventory/deduct)
        String inventoryUrl = "http://inventory-service:8080/api/inventory/deduct?sku="
                + order.getSku() + "&quantity=" + order.getQuantity();
        try {
            restClient.post()
                    .uri(inventoryUrl)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            return ResponseEntity.badRequest().body("Failed: Insufficient stock or invalid SKU " + order.getSku());
        }

        order.setStatus("CONFIRMED");
        FlashOrder savedOrder = orderRepo.save(order);

        // 2. Call Payment Microservice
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

        // 3. Call Notification Microservice
        Map<String, Object> notificationRequest = Map.of(
                "message", "Order #" + savedOrder.getId() + " confirmed for " + savedOrder.getCustomerEmail() + " (SKU: " + savedOrder.getSku() + ")"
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