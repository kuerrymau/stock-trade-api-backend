package com.backendapi.stocktradeapp.service;

import com.backendapi.stocktradeapp.entity.Trade;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Trade operations
 * Defines business logic for trade management, validation, and aggregation
 */
public interface TradeService {

    /**
     * Create a new trade
     *
     * @param trade the trade to create
     * @return the created trade
     * @throws IllegalArgumentException if trade is invalid or duplicate
     */
    Trade createTrade(Trade trade);

    /**
     * Get trade by ID
     *
     * @param id the trade ID
     * @return the trade if found
     */
    Optional<Trade> getTradeById(Long id);

    /**
     * Get all trades
     *
     * @return list of all trades
     */
    List<Trade> getAllTrades();

    /**
     * Update an existing trade
     *
     * @param id the trade ID
     * @param trade the updated trade data
     * @return the updated trade
     */
    Trade updateTrade(Long id, Trade trade);

    /**
     * Delete a trade
     *
     * @param id the trade ID
     */
    void deleteTrade(Long id);

    /**
     * Get trades by symbol
     *
     * @param symbol the stock symbol
     * @return list of trades for the symbol
     */
    List<Trade> getTradesBySymbol(String symbol);

    /**
     * Get trades by user ID
     *
     * @param userId the user ID
     * @return list of trades for the user
     */
    List<Trade> getTradesByUserId(String userId);

    /**
     * Get trades by trade type
     *
     * @param tradeType the trade type (BUY or SELL)
     * @return list of trades of the specified type
     */
    List<Trade> getTradesByType(Trade.TradeType tradeType);

    /**
     * Get trades within a date range
     *
     * @param startDate the start date
     * @param endDate the end date
     * @return list of trades within the date range
     */
    List<Trade> getTradesByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Get trades for a specific user within a date range
     *
     * @param userId the user ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of trades for the user within the date range
     */
    List<Trade> getTradesByUserIdAndDateRange(String userId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Validate if trade is a duplicate
     * Checks if a similar trade (same symbol, user, quantity, price) exists within the last minute
     *
     * @param trade the trade to validate
     * @return true if trade is a duplicate, false otherwise
     */
    boolean isDuplicateTrade(Trade trade);

    /**
     * Get stock price aggregation (sum of all trade values) for a symbol
     *
     * @param symbol the stock symbol
     * @return total transaction value for the symbol
     */
    StockAggregation getStockAggregationBySymbol(String symbol);

    /**
     * Get stock price aggregation for a symbol and user
     *
     * @param symbol the stock symbol
     * @param userId the user ID
     * @return aggregated trade data for the symbol and user
     */
    StockAggregation getStockAggregationBySymbolAndUser(String symbol, String userId);

    /**
     * Get stock price aggregation for user across all symbols
     *
     * @param userId the user ID
     * @return user's aggregated trade data
     */
    UserTradeAggregation getUserTradeAggregation(String userId);

    /**
     * Data transfer object for stock aggregation
     */
    class StockAggregation {
        public String symbol;
        public long tradeCount;
        public java.math.BigDecimal totalValue;
        public java.math.BigDecimal averagePrice;
        public java.math.BigDecimal highestPrice;
        public java.math.BigDecimal lowestPrice;
        public int totalQuantity;

        public StockAggregation(String symbol, long tradeCount, java.math.BigDecimal totalValue,
                                java.math.BigDecimal averagePrice, java.math.BigDecimal highestPrice,
                                java.math.BigDecimal lowestPrice, int totalQuantity) {
            this.symbol = symbol;
            this.tradeCount = tradeCount;
            this.totalValue = totalValue;
            this.averagePrice = averagePrice;
            this.highestPrice = highestPrice;
            this.lowestPrice = lowestPrice;
            this.totalQuantity = totalQuantity;
        }
    }

    /**
     * Data transfer object for user trade aggregation
     */
    class UserTradeAggregation {
        public String userId;
        public long totalTrades;
        public java.math.BigDecimal totalInvested;
        public java.math.BigDecimal totalRealized;
        public int uniqueSymbols;

        public UserTradeAggregation(String userId, long totalTrades, java.math.BigDecimal totalInvested,
                                    java.math.BigDecimal totalRealized, int uniqueSymbols) {
            this.userId = userId;
            this.totalTrades = totalTrades;
            this.totalInvested = totalInvested;
            this.totalRealized = totalRealized;
            this.uniqueSymbols = uniqueSymbols;
        }
    }
}
