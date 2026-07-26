package com.appointment.api.dto;

import com.appointment.api.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class AuthDtos {

    @Data
    public static class RegisterRequest {
        @NotBlank private String name;
        @Email @NotBlank private String email;
        @NotBlank private String password;
        @NotNull private User.Role role; // ADMIN, DOCTOR, PATIENT
        private String specialization; // required if role = DOCTOR
        private String phone;
    }

    @Data
    public static class LoginRequest {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data
    public static class AuthResponse {
        private String token;
        private String email;
        private User.Role role;

        public AuthResponse(String token, String email, User.Role role) {
            this.token = token;
            this.email = email;
            this.role = role;
        }
    }
}
