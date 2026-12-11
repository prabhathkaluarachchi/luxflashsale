package com.luxeretail.flashsale.order;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "flash_orders")
@Data @NoArgsConstructor @AllArgsConstructor
public class FlashOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sku;
    private Integer quantity;
    private Double totalAmount;
    private String customerEmail;
    private String status; // CONFIRMED, OUT_OF_STOCK
    private LocalDateTime createdAt = LocalDateTime.now();
}