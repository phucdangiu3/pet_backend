package com.example.backend_project.dto.response;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

public final class OrderDto {

    @Data
    public static class Create {
        @NotEmpty private List<OrderItemDto> orderItems;
        @NotNull private ShippingAddressDto shippingAddress;
        @NotBlank private String paymentMethod;
        @NotNull private Double itemsPrice;
        @NotNull private Double shippingPrice;
        @NotNull private Double totalPrice;
        private String discountCode;
        private String note;
        private String email;

    }

    @Data
    public static class Update {
        private Boolean isPaid;
        private Boolean isDelivered;
    }

    @Data
    public static class View {
        private Long id;
        private Long userId;
        private List<OrderItemDto> orderItems;
        private ShippingAddressDto shippingAddress;
        private String paymentMethod;
        private Double itemsPrice;
        private Double shippingPrice;
        private Double totalPrice;
        private String discountCode;
        private Boolean isPaid;
        private Boolean isDelivered;
    }

    @Data
    public static class OrderItemDto {
        private String name;
        private Integer amount;
        private String image;
        private Double price;
        private Double discount;
        private Long productId;
    }

    @Data
    public static class ShippingAddressDto {
        private String fullName;
        private String address;
        private String city;
        private String phone;
    }
}
