package com.backendapi.stocktradeapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Authentication Response DTO
 * Returns JWT tokens and user information after successful authentication
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User authentication response")
public class AuthResponse {

    @JsonProperty("access_token")
    @Schema(description = "JWT access token for API requests", example = "eyJhbGciOiJIUzUxMiJ9...")
    private String accessToken;

    @JsonProperty("refresh_token")
    @Schema(description = "JWT refresh token for obtaining new access tokens", example = "eyJhbGciOiJIUzUxMiJ9...")
    private String refreshToken;

    @JsonProperty("token_type")
    @Schema(description = "Token type", example = "Bearer")
    @Default
    private String tokenType = "Bearer";

    @JsonProperty("username")
    @Schema(description = "Authenticated username", example = "admin")
    private String username;

    @JsonProperty("roles")
    @Schema(description = "User roles/authorities", example = "[\"ADMIN\", \"USER\"]")
    private List<String> roles;

    @JsonProperty("expires_in")
    @Schema(description = "Access token expiration time in milliseconds")
    private Long expiresIn;

    /**
     * Create AuthResponse with token type prefix
     * 
     * @param accessToken the access token
     * @param refreshToken the refresh token
     * @param username the username
     * @param roles the user roles
     * @param expiresIn expiration time
     * @return AuthResponse instance
     */
    public static AuthResponse of(String accessToken, String refreshToken, String username, List<String> roles, Long expiresIn) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .username(username)
                .roles(roles)
                .expiresIn(expiresIn)
                .build();
    }
}
