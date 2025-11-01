// src/main/java/com/example/backend_project/entity/Discount.java
package com.example.backend_project.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "discounts")
@Getter
@Setter
public class Discount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;  // Mã giảm giá

    @Column(nullable = false)
    private String type;  // "percent" hoặc "amount"

    @Column(nullable = false)
    private Double value; // Giá trị giảm

    @Column(name = "description")
    private String desc;  // Mô tả

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "min_value", nullable = false)
    private Double minValue;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
