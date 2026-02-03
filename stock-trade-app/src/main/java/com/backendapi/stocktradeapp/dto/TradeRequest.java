package com.backendapi.stocktradeapp.dto;

import com.backendapi.stocktradeapp.entity.Trade;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for Trade requests (POST/PUT)
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TradeRequest {

    @NotBlank(message = "Stock symbol cannot be blank")
    @Size(min = 1, max = 10, message = "Stock symbol must be between 1 and 10 characters")
    private String symbol;

    @NotNull(message = "Trade type cannot be null")
    private String tradeType; // BUY or SELL

    @NotNull(message = "Quantity cannot be null")
    @Positive(message = "Quantity must be greater than 0")
    private Integer quantity;

    @NotNull(message = "Price cannot be null")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    @NotNull(message = "Total value cannot be null")
    @DecimalMin(value = "0.01", message = "Total value must be greater than 0")
    private BigDecimal totalValue;

    @NotNull(message = "Timestamp cannot be null")
    private LocalDateTime timestamp;

    @NotNull(message = "User information is required")
    @Valid
    private UserRequest user;

    private String notes;

    /**
     * Convert TradeRequest to Trade entity
     */
    public Trade toEntity() {
        Trade trade = new Trade();
        trade.setSymbol(this.symbol);
        trade.setTradeType(Trade.TradeType.valueOf(this.tradeType.toUpperCase()));
        trade.setQuantity(this.quantity);
        trade.setPrice(this.price);
        trade.setTotalValue(this.totalValue);
        trade.setTimestamp(this.timestamp);
        trade.setNotes(this.notes);

        if (this.user != null) {
            trade.setUser(this.user.toEmbeddable());
        }

        return trade;
    }

    /**
     * Nested DTO for User
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserRequest {

        @NotBlank(message = "User ID cannot be blank")
        @JsonProperty("user_id")
        private String userId;

        @NotBlank(message = "Username cannot be blank")
        private String username;

        @Email(message = "Email should be valid")
        @NotBlank(message = "Email cannot be blank")
        private String email;

        /**
         * Convert UserRequest to User embeddable
         */
        public com.backendapi.stocktradeapp.entity.User toEmbeddable() {
            return new com.backendapi.stocktradeapp.entity.User(this.userId, this.username, this.email);
        }
    }
}
