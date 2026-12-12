package com.luxeretail.flashsale.order;

import com.luxeretail.flashsale.inventory.InventoryService;
import com.luxeretail.flashsale.notification.NotificationService;
import com.luxeretail.flashsale.payment.PaymentService;
import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Profile("order")
public class OrderController {
    private final OrderRepository orderRepo;
    private final InventoryService inventoryService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<?> placeOrder(@RequestBody FlashOrder order) {
        boolean reserved = inventoryService.reserveStock(order.getSku(), order.getQuantity());
        if (!reserved) {
            return ResponseEntity.badRequest().body("Failed: Insufficient stock for SKU " + order.getSku());
        }

        order.setStatus("CONFIRMED");
        FlashOrder savedOrder = orderRepo.save(order);

        // Process payment & trigger notification
        paymentService.processPayment(savedOrder.getId(), savedOrder.getTotalAmount());
        notificationService.sendOrderConfirmation(savedOrder.getCustomerEmail(), savedOrder.getId(), savedOrder.getSku());

        return ResponseEntity.ok(savedOrder);
    }

    @GetMapping
    public List<FlashOrder> getAllOrders() {
        return orderRepo.findAll();
    }
}