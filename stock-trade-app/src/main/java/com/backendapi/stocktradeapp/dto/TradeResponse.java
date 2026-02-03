package com.backendapi.stocktradeapp.dto;

import com.backendapi.stocktradeapp.entity.Trade;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for Trade responses
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TradeResponse {

    private Long id;
    private String symbol;
    @JsonProperty("trade_type")
    private String tradeType;
    private Integer quantity;
    private BigDecimal price;
    @JsonProperty("total_value")
    private BigDecimal totalValue;
    private LocalDateTime timestamp;
    private UserResponse user;
    private String notes;
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

    /**
     * Convert Trade entity to TradeResponse
     */
    public static TradeResponse fromEntity(Trade trade) {
        TradeResponse response = new TradeResponse();
        response.setId(trade.getId());
        response.setSymbol(trade.getSymbol());
        response.setTradeType(trade.getTradeType().name());
        response.setQuantity(trade.getQuantity());
        response.setPrice(trade.getPrice());
        response.setTotalValue(trade.getTotalValue());
        response.setTimestamp(trade.getTimestamp());
        response.setNotes(trade.getNotes());
        response.setCreatedAt(trade.getCreatedAt());
        response.setUpdatedAt(trade.getUpdatedAt());

        if (trade.getUser() != null) {
            response.setUser(UserResponse.fromEmbeddable(trade.getUser()));
        }

        return response;
    }

    /**
     * Nested DTO for User
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserResponse {

        @JsonProperty("user_id")
        private String userId;
        private String username;
        private String email;

        /**
         * Convert User embeddable to UserResponse
         */
        public static UserResponse fromEmbeddable(com.backendapi.stocktradeapp.entity.User user) {
            return new UserResponse(user.getUserId(), user.getUsername(), user.getEmail());
        }
    }
}
