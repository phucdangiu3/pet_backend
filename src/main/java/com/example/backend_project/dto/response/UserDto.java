package com.example.backend_project.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

public final class UserDto {

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class SignUp {
        @NotBlank(message = "Tên không được để trống")
        private String name;

        @Email(message = "Email không hợp lệ")
        @NotBlank(message = "Email không được để trống")
        private String email;

        @Size(min = 6, message = "Password ít nhất 6 ký tự")
        @NotBlank(message = "Password không được để trống")
        private String password;

        @NotBlank(message = "Vui lòng xác nhận mật khẩu")
        private String confirmPassword;

        @Pattern(regexp = "^0\\d{9,10}$", message = "Phone không hợp lệ")
        @NotBlank(message = "Số điện thoại không được để trống")
        private String phone;

        private Boolean isAdmin = false;
    }


    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Login {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Update {
        private String name;
        private String phone;
        private String address;
        private String avatar;
        private String city;
        private String password;
        private Boolean isAdmin;

    }


    @Data @NoArgsConstructor @AllArgsConstructor @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class View {
        private Long id;
        private String name;
        private String email;
        @JsonProperty("isAdmin")
        private Boolean isAdmin;
        private String phone;
        private String address;
        private String avatar;
        private String city;
    }

    // (tùy chọn) thêm no-args để dễ deserialize khi cần
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class DeleteMany {
        private List<Long> ids;
    }
}
