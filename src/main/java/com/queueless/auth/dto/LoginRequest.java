package com.queueless.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 254, message = "Email cannot exceed 254 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(max = 64, message = "Password cannot exceed 64 characters")
        String password

) {

    @Override
    public String toString() {
        return "LoginRequest[password=REDACTED]";
    }
}