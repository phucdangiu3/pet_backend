// src/main/java/com/example/backend_project/entity/Order.java
package com.example.backend_project.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter @Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "user_id", nullable = false)
    private Long userId;

    // danh sách sản phẩm trong đơn
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems;

    // shippingAddress.fullName / address / city / phone
    @Column(name = "full_name")
    private String fullName;
    private String address;
    private String city;
    private String phone;

    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;

    @Column(name = "items_price", nullable = false)
    private Double itemsPrice;

    @Column(name = "shipping_price", nullable = false)
    private Double shippingPrice;

    @Column(name = "total_price", nullable = false)
    private Double totalPrice;

    @Column(name = "discount_code")
    private String discountCode;

    @Column(name = "is_paid", nullable = false)
    private Boolean isPaid = false;

    @Column(name = "is_delivered", nullable = false)
    private Boolean isDelivered = false;

    @Column(name = "order_code", unique = true)
    private String orderCode;  // Mã đơn hàng cho VNPay mapping

    @Column(name = "paid_at")
    private Instant paidAt;    // Thời gian thanh toán

    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    public void prePersist() {
        if (orderCode == null) {
            orderCode = "ORD-" + System.currentTimeMillis();
        }
    }
}
