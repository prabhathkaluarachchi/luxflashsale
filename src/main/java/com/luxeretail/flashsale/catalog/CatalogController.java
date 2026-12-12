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
    public Product addProduct(@RequestBody Map<String, Object> payload) {
        Product product = new Product();
        if (payload.get("id") != null) {
            product.setId(Long.valueOf(payload.get("id").toString()));
        }
        if (payload.get("sku") != null) {
            product.setSku(payload.get("sku").toString());
        }
        if (payload.get("name") != null) {
            product.setName(payload.get("name").toString());
        }
        if (payload.get("price") != null) {
            product.setPrice(Double.valueOf(payload.get("price").toString()));
        }
        if (payload.get("flashSaleActive") != null) {
            product.setFlashSaleActive(Boolean.parseBoolean(payload.get("flashSaleActive").toString()));
        }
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