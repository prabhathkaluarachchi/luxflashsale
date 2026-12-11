package com.luxeretail.flashsale.inventory;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventory")
@Data @NoArgsConstructor @AllArgsConstructor
public class InventoryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String sku;
    private Integer availableStock;
}