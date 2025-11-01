// src/main/java/com/example/backend_project/dto/response/CommentDto.java
package com.example.backend_project.dto.response;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.Instant;
import java.util.List;

public final class CommentDto {

    @Data
    public static class Create {
        @NotBlank
        private String content;

        @NotNull
        private Long productId;

        @NotNull
        private Long userId;

        private List<String> images;

        @NotNull
        @Min(1)
        @Max(5)
        private Integer rating;
    }

    @Data
    public static class Update {
        private String content;
        @Min(1)
        @Max(5)
        private Integer rating;
        private List<String> images;
    }

    @Data
    public static class View {
        private Long id;
        private String content;
        private Long productId;
        private Long userId;
        private String userName;
        private List<String> images;
        private Integer rating;
        private Instant createdAt;
        private Instant updatedAt;
    }
}
