package com.example.backend_project.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "products")
@Getter
@Setter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String image; // ảnh chính

    private String hoverImage; // ảnh hover


    @Column(name = "images_json", columnDefinition = "JSON")
    @Convert(converter = com.example.backend_project.util.StringListJsonConverter.class)
    private List<String> images; // danh sách ảnh phụ

    @Column(nullable = false)
    private String type;

    private String manufacturer;
    private String color;
    private String tag;

    @Column(nullable = false)
    private Double price;

    @Column(name = "count_in_stock", nullable = false)
    private Integer countInStock;

    @Column(nullable = false)
    private Double rating;

    @Lob
    @Column
    private String description;

    private Double discount;
    private Integer selled;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
