package com.backendapi.stocktradeapp.repository;

import com.backendapi.stocktradeapp.entity.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Trade entity
 * Provides CRUD operations and custom queries for trade data
 */
@Repository
public interface TradeRepository extends JpaRepository<Trade, Long> {

    /**
     * Find all trades by symbol
     *
     * @param symbol the stock symbol
     * @return list of trades matching the symbol
     */
    List<Trade> findBySymbol(String symbol);

    /**
     * Find all trades by user ID
     *
     * @param userId the user ID
     * @return list of trades for the specified user
     */
    @Query("SELECT t FROM Trade t WHERE t.user.userId = :userId")
    List<Trade> findByUserId(@Param("userId") String userId);

    /**
     * Find all trades by trade type
     *
     * @param tradeType the trade type (BUY or SELL)
     * @return list of trades of the specified type
     */
    List<Trade> findByTradeType(Trade.TradeType tradeType);

    /**
     * Find trades by symbol and user ID
     *
     * @param symbol the stock symbol
     * @param userId the user ID
     * @return list of trades matching both criteria
     */
    @Query("SELECT t FROM Trade t WHERE t.symbol = :symbol AND t.user.userId = :userId")
    List<Trade> findBySymbolAndUserId(@Param("symbol") String symbol, @Param("userId") String userId);

    /**
     * Find trades within a date range
     *
     * @param startDate the start date
     * @param endDate the end date
     * @return list of trades within the date range
     */
    @Query("SELECT t FROM Trade t WHERE t.timestamp BETWEEN :startDate AND :endDate ORDER BY t.timestamp DESC")
    List<Trade> findTradesByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Find trades by user ID and date range
     *
     * @param userId the user ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of trades for the user within the date range
     */
    @Query("SELECT t FROM Trade t WHERE t.user.userId = :userId AND t.timestamp BETWEEN :startDate AND :endDate ORDER BY t.timestamp DESC")
    List<Trade> findTradesByUserIdAndDateRange(@Param("userId") String userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Count trades by symbol
     *
     * @param symbol the stock symbol
     * @return count of trades for the symbol
     */
    long countBySymbol(String symbol);

    /**
     * Count trades by user ID
     *
     * @param userId the user ID
     * @return count of trades for the user
     */
    @Query("SELECT COUNT(t) FROM Trade t WHERE t.user.userId = :userId")
    long countByUserId(@Param("userId") String userId);
}
