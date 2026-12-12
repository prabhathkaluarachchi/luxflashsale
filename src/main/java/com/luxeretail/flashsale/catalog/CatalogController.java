package com.luxeretail.flashsale.catalog;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Profile;

@Profile("catalog")
@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogController {
    private final ProductRepository repo;

    @PostMapping("/products")
    public Product addProduct(@RequestBody Product product) {
        return repo.save(product);
    }

    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return repo.findAll();
    }

    @GetMapping("/products/flash")
    public List<Product> getFlashSaleProducts() {
        return repo.findByFlashSaleActiveTrue();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "catalog-service");
    }

    @GetMapping("/products/{sku}")
    public ResponseEntity<Product> getProductBySku(@PathVariable String sku) {
        return repo.findBySku(sku)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}