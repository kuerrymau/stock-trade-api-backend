package com.backendapi.stocktradeapp.entity;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Trade entity - represents a stock trade transaction
 */
@Entity
@Table(name = "trades", indexes = {
    @Index(name = "idx_trade_id", columnList = "id"),
    @Index(name = "idx_trade_symbol", columnList = "symbol"),
    @Index(name = "idx_trade_user_id", columnList = "user_id"),
    @Index(name = "idx_trade_timestamp", columnList = "timestamp")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Stock symbol cannot be blank")
    @Size(min = 1, max = 10, message = "Stock symbol must be between 1 and 10 characters")
    @Column(nullable = false, length = 10)
    private String symbol;

    @NotNull(message = "Trade type cannot be null")
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TradeType tradeType;

    @NotNull(message = "Quantity cannot be null")
    @Positive(message = "Quantity must be greater than 0")
    @Column(nullable = false)
    private Integer quantity;

    @NotNull(message = "Price cannot be null")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @NotNull(message = "Total value cannot be null")
    @DecimalMin(value = "0.01", message = "Total value must be greater than 0")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalValue;

    @NotNull(message = "Timestamp cannot be null")
    @Column(nullable = false)
    private LocalDateTime timestamp;

    @NotNull(message = "User information is required")
    @Valid
    @Embedded
    private User user;

    @Column(length = 255)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Enum for trade types (BUY, SELL)
     */
    public enum TradeType {
        BUY,
        SELL
    }
}
