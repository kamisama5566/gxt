package com.guangxi.guangxitravel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RoleUpdateRequest {
    @NotBlank(message = "Role is required")
    @Pattern(regexp = "^(user|admin|USER|ADMIN)$", message = "Role must be user or admin")
    private String role;
}
