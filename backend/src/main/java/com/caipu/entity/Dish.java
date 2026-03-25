package com.caipu.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "dish")
public class Dish {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    /**
     * 食材列表，JSON格式，如：[{"name":"鸡蛋","amount":"2个"},{"name":"盐","amount":"适量"}]
     */
    @Column(columnDefinition = "TEXT")
    private String ingredients;

    /**
     * 步骤列表，JSON格式，如：[{"step":1,"desc":"打散鸡蛋","image":"url"}]
     */
    @Column(columnDefinition = "TEXT")
    private String steps;

    @Column(length = 200)
    private String tags;

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
