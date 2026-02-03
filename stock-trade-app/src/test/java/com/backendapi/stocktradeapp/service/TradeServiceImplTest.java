package com.backendapi.stocktradeapp.service;

import com.backendapi.stocktradeapp.entity.Trade;
import com.backendapi.stocktradeapp.entity.User;
import com.backendapi.stocktradeapp.exception.DuplicateTradeException;
import com.backendapi.stocktradeapp.exception.TradeNotFoundException;
import com.backendapi.stocktradeapp.repository.TradeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TradeServiceImpl using JUnit 5 and Mockito
 */
@DisplayName("TradeService Tests")
class TradeServiceImplTest {

    @Mock
    private TradeRepository tradeRepository;

    @InjectMocks
    private TradeServiceImpl tradeService;

    private Trade testTrade;
    private User testUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setup test data
        testUser = new User("user123", "John Doe", "john@example.com");
        testTrade = new Trade();
        testTrade.setId(1L);
        testTrade.setSymbol("AAPL");
        testTrade.setTradeType(Trade.TradeType.BUY);
        testTrade.setQuantity(100);
        testTrade.setPrice(BigDecimal.valueOf(150.00));
        testTrade.setTotalValue(BigDecimal.valueOf(15000.00));
        testTrade.setTimestamp(LocalDateTime.now());
        testTrade.setUser(testUser);
        testTrade.setNotes("Test trade");
    }

    @Test
    @DisplayName("Should create trade successfully")
    void testCreateTrade_Success() {
        // Arrange
        when(tradeRepository.findBySymbolAndUserId(anyString(), anyString())).thenReturn(Arrays.asList());
        when(tradeRepository.save(any(Trade.class))).thenReturn(testTrade);

        // Act
        Trade createdTrade = tradeService.createTrade(testTrade);

        // Assert
        assertNotNull(createdTrade);
        assertEquals("AAPL", createdTrade.getSymbol());
        assertEquals(100, createdTrade.getQuantity());
        verify(tradeRepository, times(1)).save(any(Trade.class));
    }

    @Test
    @DisplayName("Should throw DuplicateTradeException when creating duplicate trade")
    void testCreateTrade_DuplicateDetected() {
        // Arrange
        Trade existingTrade = new Trade();
        existingTrade.setSymbol("AAPL");
        existingTrade.setQuantity(100);
        existingTrade.setPrice(BigDecimal.valueOf(150.00));
        existingTrade.setTradeType(Trade.TradeType.BUY);
        existingTrade.setTimestamp(LocalDateTime.now().minusSeconds(30));
        existingTrade.setUser(testUser);

        when(tradeRepository.findBySymbolAndUserId("AAPL", "user123"))
                .thenReturn(Arrays.asList(existingTrade));

        // Act & Assert
        assertThrows(DuplicateTradeException.class, () -> tradeService.createTrade(testTrade));
        verify(tradeRepository, never()).save(any(Trade.class));
    }

    @Test
    @DisplayName("Should get trade by ID successfully")
    void testGetTradeById_Success() {
        // Arrange
        when(tradeRepository.findById(1L)).thenReturn(Optional.of(testTrade));

        // Act
        Optional<Trade> result = tradeService.getTradeById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("AAPL", result.get().getSymbol());
        verify(tradeRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should return empty Optional when trade not found")
    void testGetTradeById_NotFound() {
        // Arrange
        when(tradeRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Trade> result = tradeService.getTradeById(999L);

        // Assert
        assertFalse(result.isPresent());
        verify(tradeRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should get all trades successfully")
    void testGetAllTrades_Success() {
        // Arrange
        List<Trade> trades = Arrays.asList(testTrade);
        when(tradeRepository.findAll()).thenReturn(trades);

        // Act
        List<Trade> result = tradeService.getAllTrades();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(tradeRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should update trade successfully")
    void testUpdateTrade_Success() {
        // Arrange
        Trade updatedTrade = new Trade();
        updatedTrade.setSymbol("MSFT");
        updatedTrade.setQuantity(50);
        updatedTrade.setPrice(BigDecimal.valueOf(300.00));
        updatedTrade.setTotalValue(BigDecimal.valueOf(15000.00));
        updatedTrade.setTradeType(Trade.TradeType.SELL);
        updatedTrade.setTimestamp(LocalDateTime.now());
        updatedTrade.setUser(testUser);

        when(tradeRepository.findById(1L)).thenReturn(Optional.of(testTrade));
        when(tradeRepository.save(any(Trade.class))).thenReturn(updatedTrade);

        // Act
        Trade result = tradeService.updateTrade(1L, updatedTrade);

        // Assert
        assertNotNull(result);
        assertEquals("MSFT", result.getSymbol());
        verify(tradeRepository, times(1)).findById(1L);
        verify(tradeRepository, times(1)).save(any(Trade.class));
    }

    @Test
    @DisplayName("Should throw TradeNotFoundException when updating non-existent trade")
    void testUpdateTrade_NotFound() {
        // Arrange
        when(tradeRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(TradeNotFoundException.class, () -> tradeService.updateTrade(999L, testTrade));
        verify(tradeRepository, never()).save(any(Trade.class));
    }

    @Test
    @DisplayName("Should delete trade successfully")
    void testDeleteTrade_Success() {
        // Arrange
        when(tradeRepository.existsById(1L)).thenReturn(true);

        // Act
        tradeService.deleteTrade(1L);

        // Assert
        verify(tradeRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw TradeNotFoundException when deleting non-existent trade")
    void testDeleteTrade_NotFound() {
        // Arrange
        when(tradeRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(TradeNotFoundException.class, () -> tradeService.deleteTrade(999L));
        verify(tradeRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should get trades by symbol")
    void testGetTradesBySymbol() {
        // Arrange
        List<Trade> trades = Arrays.asList(testTrade);
        when(tradeRepository.findBySymbol("AAPL")).thenReturn(trades);

        // Act
        List<Trade> result = tradeService.getTradesBySymbol("AAPL");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(tradeRepository, times(1)).findBySymbol("AAPL");
    }

    @Test
    @DisplayName("Should get trades by user ID")
    void testGetTradesByUserId() {
        // Arrange
        List<Trade> trades = Arrays.asList(testTrade);
        when(tradeRepository.findByUserId("user123")).thenReturn(trades);

        // Act
        List<Trade> result = tradeService.getTradesByUserId("user123");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(tradeRepository, times(1)).findByUserId("user123");
    }

    @Test
    @DisplayName("Should get stock aggregation by symbol")
    void testGetStockAggregationBySymbol() {
        // Arrange
        List<Trade> trades = Arrays.asList(testTrade);
        when(tradeRepository.findBySymbol("AAPL")).thenReturn(trades);

        // Act
        TradeService.StockAggregation result = tradeService.getStockAggregationBySymbol("AAPL");

        // Assert
        assertNotNull(result);
        assertEquals("AAPL", result.symbol);
        assertEquals(1, result.tradeCount);
        assertEquals(100, result.totalQuantity);
        verify(tradeRepository, times(1)).findBySymbol("AAPL");
    }

    @Test
    @DisplayName("Should get user trade aggregation")
    void testGetUserTradeAggregation() {
        // Arrange
        List<Trade> trades = Arrays.asList(testTrade);
        when(tradeRepository.findByUserId("user123")).thenReturn(trades);

        // Act
        TradeService.UserTradeAggregation result = tradeService.getUserTradeAggregation("user123");

        // Assert
        assertNotNull(result);
        assertEquals("user123", result.userId);
        assertEquals(1, result.totalTrades);
        assertEquals(1, result.uniqueSymbols);
        verify(tradeRepository, times(1)).findByUserId("user123");
    }

    @Test
    @DisplayName("Should detect duplicate trade")
    void testIsDuplicateTrade() {
        // Arrange
        Trade recentTrade = new Trade();
        recentTrade.setSymbol("AAPL");
        recentTrade.setQuantity(100);
        recentTrade.setPrice(BigDecimal.valueOf(150.00));
        recentTrade.setTradeType(Trade.TradeType.BUY);
        recentTrade.setTimestamp(LocalDateTime.now().minusSeconds(30));
        recentTrade.setUser(testUser);

        when(tradeRepository.findBySymbolAndUserId("AAPL", "user123"))
                .thenReturn(Arrays.asList(recentTrade));

        // Act
        boolean isDuplicate = tradeService.isDuplicateTrade(testTrade);

        // Assert
        assertTrue(isDuplicate);
    }

    @Test
    @DisplayName("Should not detect duplicate for old trades")
    void testIsDuplicateTrade_OldTrade() {
        // Arrange
        Trade oldTrade = new Trade();
        oldTrade.setSymbol("AAPL");
        oldTrade.setQuantity(100);
        oldTrade.setPrice(BigDecimal.valueOf(150.00));
        oldTrade.setTradeType(Trade.TradeType.BUY);
        oldTrade.setTimestamp(LocalDateTime.now().minusMinutes(5)); // Outside 1-minute window
        oldTrade.setUser(testUser);

        when(tradeRepository.findBySymbolAndUserId("AAPL", "user123"))
                .thenReturn(Arrays.asList(oldTrade));

        // Act
        boolean isDuplicate = tradeService.isDuplicateTrade(testTrade);

        // Assert
        assertFalse(isDuplicate);
    }
}
