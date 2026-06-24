package com.guangxi.guangxitravel.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Username is required")
    @Pattern(regexp = "^[a-zA-Z0-9_]{4,20}$", message = "Username must contain only letters, numbers, and underscores")
    private String username;

    @Size(max = 30, message = "Nickname length must be at most 30")
    private String nickname;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 64, message = "Password length must be between 6 and 64")
    private String password;

    @Email(message = "Email format is invalid")
    private String email;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "Phone format is invalid")
    private String phone;

    @Pattern(regexp = "^$|^(user|admin|USER|ADMIN)$", message = "Role must be user or admin")
    private String role;
}
