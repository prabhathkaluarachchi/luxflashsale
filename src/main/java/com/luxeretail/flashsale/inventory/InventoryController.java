package com.luxeretail.flashsale.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

// Isolates this controller to run exclusively in the inventory-service container (Port 8082)
@Profile("inventory")
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryRepository repo;

    // Add or update stock levels for a product SKU
    @PostMapping("/stock")
    public InventoryItem addStock(@RequestBody Map<String, Object> payload) {
        InventoryItem item = new InventoryItem();
        if (payload.get("sku") != null) {
            item.setSku(payload.get("sku").toString());
        }
        if (payload.get("availableStock") != null) {
            item.setAvailableStock(Integer.parseInt(payload.get("availableStock").toString()));
        }
        return repo.save(item);
    }

    // Retrieve all available inventory records
    @GetMapping
    public List<InventoryItem> getAllStock() {
        return repo.findAll();
    }

    // Check current stock availability by product SKU
    @GetMapping("/{sku}")
    public ResponseEntity<InventoryItem> getStockBySku(@PathVariable String sku) {
        return repo.findBySku(sku)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Inter-service endpoint called by order-service to reserve and deduct stock during flash sales
    @PostMapping("/deduct")
    public ResponseEntity<InventoryItem> deductStock(@RequestParam String sku, @RequestParam int quantity) {
        return repo.findBySku(sku)
                .map(item -> {
                    // Reject deduction if requested quantity exceeds available stock
                    if (item.getAvailableStock() < quantity) {
                        return ResponseEntity.badRequest().<InventoryItem>build();
                    }
                    item.setAvailableStock(item.getAvailableStock() - quantity);
                    return ResponseEntity.ok(repo.save(item));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}