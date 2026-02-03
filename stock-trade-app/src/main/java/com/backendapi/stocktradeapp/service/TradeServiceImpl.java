package com.backendapi.stocktradeapp.service;

import com.backendapi.stocktradeapp.entity.Trade;
import com.backendapi.stocktradeapp.exception.DuplicateTradeException;
import com.backendapi.stocktradeapp.exception.InvalidTradeException;
import com.backendapi.stocktradeapp.exception.TradeNotFoundException;
import com.backendapi.stocktradeapp.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of TradeService
 * Provides business logic for trade operations, validation, and aggregation
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TradeServiceImpl implements TradeService {

    private final TradeRepository tradeRepository;

    // Time window for duplicate detection (in minutes)
    private static final int DUPLICATE_CHECK_WINDOW_MINUTES = 1;

    @Override
    public Trade createTrade(Trade trade) {
        log.info("Creating new trade for symbol: {}, user: {}", trade.getSymbol(), trade.getUser().getUserId());

        // Validate for duplicates
        if (isDuplicateTrade(trade)) {
            throw new DuplicateTradeException(trade.getSymbol(), trade.getUser().getUserId());
        }

        Trade savedTrade = tradeRepository.save(trade);
        log.info("Trade created successfully with ID: {}", savedTrade.getId());
        return savedTrade;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Trade> getTradeById(Long id) {
        log.info("Fetching trade with ID: {}", id);
        return tradeRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trade> getAllTrades() {
        log.info("Fetching all trades");
        return tradeRepository.findAll();
    }

    @Override
    public Trade updateTrade(Long id, Trade trade) {
        log.info("Updating trade with ID: {}", id);

        Trade existingTrade = tradeRepository.findById(id)
                .orElseThrow(() -> new TradeNotFoundException(id));

        existingTrade.setSymbol(trade.getSymbol());
        existingTrade.setTradeType(trade.getTradeType());
        existingTrade.setQuantity(trade.getQuantity());
        existingTrade.setPrice(trade.getPrice());
        existingTrade.setTotalValue(trade.getTotalValue());
        existingTrade.setTimestamp(trade.getTimestamp());
        existingTrade.setUser(trade.getUser());
        existingTrade.setNotes(trade.getNotes());

        Trade updatedTrade = tradeRepository.save(existingTrade);
        log.info("Trade updated successfully with ID: {}", id);
        return updatedTrade;
    }

    @Override
    public void deleteTrade(Long id) {
        log.info("Deleting trade with ID: {}", id);

        if (!tradeRepository.existsById(id)) {
            throw new TradeNotFoundException(id);
        }

        tradeRepository.deleteById(id);
        log.info("Trade deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trade> getTradesBySymbol(String symbol) {
        log.info("Fetching trades for symbol: {}", symbol);
        return tradeRepository.findBySymbol(symbol);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trade> getTradesByUserId(String userId) {
        log.info("Fetching trades for user: {}", userId);
        return tradeRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trade> getTradesByType(Trade.TradeType tradeType) {
        log.info("Fetching trades of type: {}", tradeType);
        return tradeRepository.findByTradeType(tradeType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trade> getTradesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Fetching trades between {} and {}", startDate, endDate);
        return tradeRepository.findTradesByDateRange(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trade> getTradesByUserIdAndDateRange(String userId, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Fetching trades for user {} between {} and {}", userId, startDate, endDate);
        return tradeRepository.findTradesByUserIdAndDateRange(userId, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDuplicateTrade(Trade trade) {
        log.debug("Checking for duplicate trade: symbol={}, user={}", trade.getSymbol(), trade.getUser().getUserId());

        // Get the time window for duplicate check
        LocalDateTime checkTime = LocalDateTime.now().minusMinutes(DUPLICATE_CHECK_WINDOW_MINUTES);

        // Fetch recent trades for the same symbol and user
        List<Trade> recentTrades = tradeRepository.findBySymbolAndUserId(trade.getSymbol(), trade.getUser().getUserId());

        // Check if any recent trade matches the current trade details
        boolean isDuplicate = recentTrades.stream()
                .filter(t -> t.getTimestamp().isAfter(checkTime))
                .anyMatch(t -> isSameTrade(t, trade));

        if (isDuplicate) {
            log.warn("Duplicate trade detected for symbol: {}, user: {}", trade.getSymbol(), trade.getUser().getUserId());
        }

        return isDuplicate;
    }

    /**
     * Check if two trades are the same (same quantity, price, and type)
     */
    private boolean isSameTrade(Trade trade1, Trade trade2) {
        return trade1.getQuantity().equals(trade2.getQuantity())
                && trade1.getPrice().compareTo(trade2.getPrice()) == 0
                && trade1.getTradeType() == trade2.getTradeType();
    }

    @Override
    @Transactional(readOnly = true)
    public StockAggregation getStockAggregationBySymbol(String symbol) {
        log.info("Calculating aggregation for symbol: {}", symbol);

        List<Trade> trades = tradeRepository.findBySymbol(symbol);

        if (trades.isEmpty()) {
            log.warn("No trades found for symbol: {}", symbol);
            return new StockAggregation(symbol, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0);
        }

        return calculateStockAggregation(symbol, trades);
    }

    @Override
    @Transactional(readOnly = true)
    public StockAggregation getStockAggregationBySymbolAndUser(String symbol, String userId) {
        log.info("Calculating aggregation for symbol: {}, user: {}", symbol, userId);

        List<Trade> trades = tradeRepository.findBySymbolAndUserId(symbol, userId);

        if (trades.isEmpty()) {
            log.warn("No trades found for symbol: {}, user: {}", symbol, userId);
            return new StockAggregation(symbol, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0);
        }

        return calculateStockAggregation(symbol, trades);
    }

    @Override
    @Transactional(readOnly = true)
    public UserTradeAggregation getUserTradeAggregation(String userId) {
        log.info("Calculating aggregation for user: {}", userId);

        List<Trade> userTrades = tradeRepository.findByUserId(userId);

        if (userTrades.isEmpty()) {
            log.warn("No trades found for user: {}", userId);
            return new UserTradeAggregation(userId, 0, BigDecimal.ZERO, BigDecimal.ZERO, 0);
        }

        // Count total trades
        long totalTrades = userTrades.size();

        // Calculate total invested (sum of all BUY trades)
        BigDecimal totalInvested = userTrades.stream()
                .filter(t -> t.getTradeType() == Trade.TradeType.BUY)
                .map(Trade::getTotalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate total realized (sum of all SELL trades)
        BigDecimal totalRealized = userTrades.stream()
                .filter(t -> t.getTradeType() == Trade.TradeType.SELL)
                .map(Trade::getTotalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Count unique symbols
        int uniqueSymbols = (int) userTrades.stream()
                .map(Trade::getSymbol)
                .distinct()
                .count();

        log.info("User {} aggregation calculated: totalTrades={}, totalInvested={}, totalRealized={}, uniqueSymbols={}",
                userId, totalTrades, totalInvested, totalRealized, uniqueSymbols);

        return new UserTradeAggregation(userId, totalTrades, totalInvested, totalRealized, uniqueSymbols);
    }

    /**
     * Calculate aggregation statistics for a list of trades
     *
     * @param symbol the stock symbol
     * @param trades the list of trades
     * @return StockAggregation with calculated statistics
     */
    private StockAggregation calculateStockAggregation(String symbol, List<Trade> trades) {
        long tradeCount = trades.size();

        // Calculate total value
        BigDecimal totalValue = trades.stream()
                .map(Trade::getTotalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate average price
        BigDecimal averagePrice = totalValue.divide(
                BigDecimal.valueOf(tradeCount),
                2,
                RoundingMode.HALF_UP
        );

        // Find highest and lowest prices
        BigDecimal highestPrice = trades.stream()
                .map(Trade::getPrice)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);

        BigDecimal lowestPrice = trades.stream()
                .map(Trade::getPrice)
                .min(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);

        // Calculate total quantity
        int totalQuantity = trades.stream()
                .mapToInt(Trade::getQuantity)
                .sum();

        log.debug("Aggregation for {}: tradeCount={}, totalValue={}, avgPrice={}, high={}, low={}, qty={}",
                symbol, tradeCount, totalValue, averagePrice, highestPrice, lowestPrice, totalQuantity);

        return new StockAggregation(symbol, tradeCount, totalValue, averagePrice, highestPrice, lowestPrice, totalQuantity);
    }
}
