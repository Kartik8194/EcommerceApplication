package com.ecommerce.ecommerce_backend.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "Email is Required")
    @Email(message = "Please Provide a valid email")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}
