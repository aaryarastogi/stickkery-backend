package com.stickers.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cart_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "user_id", nullable = false)
    @JsonProperty("user_id")
    private Integer userId;
    
    @Column(name = "sticker_id", nullable = false)
    @JsonProperty("sticker_id")
    private String stickerId; // Can be template ID or user-created sticker ID
    
    @Column(name = "sticker_type", nullable = false, length = 50)
    @JsonProperty("sticker_type")
    private String stickerType; // "template" or "user"
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "category")
    private String category;
    
    @Column(name = "price", nullable = false, columnDefinition = "DECIMAL(10, 2)")
    private BigDecimal price;
    
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;
    
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    
    @Column(name = "image_url", columnDefinition = "TEXT")
    @JsonProperty("image_url")
    private String imageUrl;
    
    @Column(name = "specifications", columnDefinition = "TEXT")
    private String specifications; // JSON string
    
    @Column(name = "created_at")
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

