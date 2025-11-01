// src/main/java/com/example/backend_project/entity/OrderItem.java
package com.example.backend_project.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "order_items")
@Getter @Setter
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // backref về Order
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    private String name;
    private Integer amount;
    private String image;
    private Double price;
    private Double discount;

    // productId trong Node
    @Column(name = "product_id")
    private Long productId;
}
