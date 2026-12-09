
package com.queueless.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name cannot exceed 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 254, message = "Email cannot exceed 254 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 64,
              message = "Password must contain 8 to 64 characters")
        String password,

        @Size(max = 20, message = "Phone cannot exceed 20 characters")
        String phone

) {

    @Override
    public String toString() {
        return "RegisterRequest[password=REDACTED]";
    }
}
