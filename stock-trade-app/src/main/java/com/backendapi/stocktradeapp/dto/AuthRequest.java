package com.backendapi.stocktradeapp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Authentication Request DTO
 * Used for login endpoint
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User authentication request")
public class AuthRequest {

    @NotBlank(message = "Username is required")
    @Schema(description = "Username for authentication", example = "admin")
    private String username;

    @NotBlank(message = "Password is required")
    @Schema(description = "Password for authentication", example = "admin123")
    private String password;
}
