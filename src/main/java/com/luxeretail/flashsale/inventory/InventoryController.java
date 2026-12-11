package com.luxeretail.flashsale.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryRepository repo;

    @PostMapping("/stock")
    public InventoryItem addStock(@RequestBody InventoryItem item) {
        return repo.save(item);
    }

    @GetMapping
    public List<InventoryItem> getAllStock() {
        return repo.findAll();
    }

    @GetMapping("/{sku}")
    public ResponseEntity<InventoryItem> getStockBySku(@PathVariable String sku) {
        return repo.findBySku(sku)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}