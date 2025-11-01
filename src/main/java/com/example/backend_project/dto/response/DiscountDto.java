// src/main/java/com/example/backend_project/dto/response/DiscountDto.java
package com.example.backend_project.dto.response;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.Instant;
import java.time.LocalDate;

public final class DiscountDto {

    @Data
    public static class Create {
        @NotBlank private String code;
        @NotBlank private String type;
        @NotNull private Double value;
        private String desc;
        @NotNull private LocalDate startDate;
        @NotNull private LocalDate endDate;
        @NotNull private Double minValue;
    }

    @Data
    public static class Update {
        private String code;
        private String type;
        private Double value;
        private String desc;
        private LocalDate startDate;
        private LocalDate endDate;
        private Boolean active;
        private Double minValue;
    }

    @Data
    public static class View {
        private Long id;
        private String code;
        private String type;
        private Double value;
        private String desc;
        private LocalDate startDate;
        private LocalDate endDate;
        private Boolean active;
        private Double minValue;
        private Instant createdAt;
    }

    @Data
    public static class CheckRequest {
        @NotBlank private String code;
    }
}
