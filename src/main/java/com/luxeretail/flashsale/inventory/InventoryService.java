package com.luxeretail.flashsale.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository repo;

    public boolean reserveStock(String sku, int quantity) {
        InventoryItem item = repo.findBySku(sku).orElse(null);
        if (item == null || item.getAvailableStock() < quantity) {
            return false;
        }
        item.setAvailableStock(item.getAvailableStock() - quantity);
        repo.save(item);
        return true;
    }
}