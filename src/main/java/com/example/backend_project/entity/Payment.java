package com.example.backend_project.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;

@Entity
@Table(name = "payments")
@Getter
@Setter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String orderId;  // Mã đơn hàng (liên kết Order)

    @Column(nullable = false)
    private Double amount;   // Số tiền thanh toán

    @Column(nullable = false)
    private Boolean paid = false;  // Đã thanh toán hay chưa

    private String paymentUrl;     // URL thanh toán VNPay

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    private Instant paidAt;
}
