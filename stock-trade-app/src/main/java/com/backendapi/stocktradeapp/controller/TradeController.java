package com.backendapi.stocktradeapp.controller;

import com.backendapi.stocktradeapp.dto.TradeRequest;
import com.backendapi.stocktradeapp.dto.TradeResponse;
import com.backendapi.stocktradeapp.dto.StockAggregationResponse;
import com.backendapi.stocktradeapp.dto.UserTradeAggregationResponse;
import com.backendapi.stocktradeapp.entity.Trade;
import com.backendapi.stocktradeapp.service.TradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for Trade operations
 * Provides endpoints for CRUD, filtering, and aggregation of trades
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Trades", description = "Trade management and aggregation endpoints")
public class TradeController {

    private final TradeService tradeService;

    /**
     * Erase all trades - DELETE ALL DATA
     * Endpoint: DELETE /api/v1/erase
     *
     * @return ResponseEntity with success message
     */
    @DeleteMapping("/erase")
    @Operation(
            summary = "Erase all trades",
            description = "WARNING: Permanently deletes all trades from the database. This operation cannot be undone."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "All trades erased successfully"),
            @ApiResponse(responseCode = "500", description = "Failed to erase trades")
    })
    public ResponseEntity<?> eraseAllTrades() {
        log.warn("!!! ERASE ALL TRADES REQUEST !!!");

        List<Trade> allTrades = tradeService.getAllTrades();
        for (Trade trade : allTrades) {
            tradeService.deleteTrade(trade.getId());
        }
        log.info("All trades erased. Total deleted: {}", allTrades.size());
        return ResponseEntity.ok()
                .body(new ErrorResponse("success", "All trades have been erased. Total deleted: " + allTrades.size()));
    }

    /**
     * Create a new trade
     * Endpoint: POST /api/v1/trades
     *
     * @param request the trade request
     * @param bindingResult validation result
     * @return ResponseEntity with created trade (HTTP 201)
     */
    @PostMapping("/trades")
    @Operation(
            summary = "Create a new trade",
            description = "Creates a new stock trade with validation and duplicate detection"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Trade created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid trade data or validation error"),
            @ApiResponse(responseCode = "409", description = "Duplicate trade detected")
    })
    public ResponseEntity<?> createTrade(@Valid @RequestBody TradeRequest request, BindingResult bindingResult) {
        log.info("Creating new trade request: {}", request);

        if (bindingResult.hasErrors()) {
            String errors = bindingResult.getFieldErrors().stream()
                    .map(e -> e.getField() + ": " + e.getDefaultMessage())
                    .collect(Collectors.joining(", "));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("validation_error", errors));
        }

        Trade trade = request.toEntity();
        Trade createdTrade = tradeService.createTrade(trade);
        TradeResponse response = TradeResponse.fromEntity(createdTrade);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all trades
     * Endpoint: GET /api/v1/trades
     *
     * @return ResponseEntity with list of trades
     */
    @GetMapping("/trades")
    @Operation(
            summary = "Get all trades",
            description = "Retrieves a list of all trades in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of trades retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    public ResponseEntity<?> getAllTrades() {
        log.info("Fetching all trades");

        List<Trade> trades = tradeService.getAllTrades();
        List<TradeResponse> responses = trades.stream()
                .map(TradeResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Get trade by ID
     * Endpoint: GET /api/v1/trades/{id}
     *
     * @param id the trade ID
     * @return ResponseEntity with trade or 404 if not found
     */
    @GetMapping("/trades/{id}")
    @Operation(
            summary = "Get trade by ID",
            description = "Retrieves a specific trade by its ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trade found"),
            @ApiResponse(responseCode = "404", description = "Trade not found"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    public ResponseEntity<?> getTradeById(
            @Parameter(description = "Trade ID", required = true)
            @PathVariable Long id) {
        log.info("Fetching trade with ID: {}", id);

        return tradeService.getTradeById(id)
                .map(trade -> ResponseEntity.ok((Object) TradeResponse.fromEntity(trade)))
                .orElseThrow(() -> new com.backendapi.stocktradeapp.exception.TradeNotFoundException(id));
    }

    /**
     * Update a trade
     * Endpoint: PUT /api/v1/trades/{id}
     *
     * @param id the trade ID
     * @param request the updated trade request
     * @param bindingResult validation result
     * @return ResponseEntity with updated trade
     */
    @PutMapping("/trades/{id}")
    public ResponseEntity<?> updateTrade(@PathVariable Long id,
                                         @Valid @RequestBody TradeRequest request,
                                         BindingResult bindingResult) {
        log.info("Updating trade with ID: {}", id);

        if (bindingResult.hasErrors()) {
            String errors = bindingResult.getFieldErrors().stream()
                    .map(e -> e.getField() + ": " + e.getDefaultMessage())
                    .collect(Collectors.joining(", "));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("validation_error", errors));
        }

        Trade trade = request.toEntity();
        Trade updatedTrade = tradeService.updateTrade(id, trade);
        TradeResponse response = TradeResponse.fromEntity(updatedTrade);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a trade
     * Endpoint: DELETE /api/v1/trades/{id}
     *
     * @param id the trade ID
     * @return ResponseEntity with no content (HTTP 204)
     */
    @DeleteMapping("/trades/{id}")
    public ResponseEntity<?> deleteTrade(@PathVariable Long id) {
        log.info("Deleting trade with ID: {}", id);

        tradeService.deleteTrade(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get trades by user ID
     * Endpoint: GET /api/v1/trades/users/{userId}
     *
     * @param userId the user ID
     * @return ResponseEntity with list of user trades
     */
    @GetMapping("/trades/users/{userId}")
    public ResponseEntity<?> getTradesByUserId(@PathVariable String userId) {
        log.info("Fetching trades for user: {}", userId);

        List<Trade> trades = tradeService.getTradesByUserId(userId);
        List<TradeResponse> responses = trades.stream()
                .map(TradeResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Get trades by user ID and date range
     * Endpoint: GET /api/v1/trades/users/{userId}/range?start={startDate}&end={endDate}
     *
     * @param userId the user ID
     * @param startDate the start date (ISO 8601 format)
     * @param endDate the end date (ISO 8601 format)
     * @return ResponseEntity with list of trades
     */
    @GetMapping("/trades/users/{userId}/range")
    public ResponseEntity<?> getTradesByUserIdAndDateRange(
            @PathVariable String userId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        log.info("Fetching trades for user {} between {} and {}", userId, startDate, endDate);

        LocalDateTime start = LocalDateTime.parse(startDate);
        LocalDateTime end = LocalDateTime.parse(endDate);
        List<Trade> trades = tradeService.getTradesByUserIdAndDateRange(userId, start, end);
        List<TradeResponse> responses = trades.stream()
                .map(TradeResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Get trades by stock symbol
     * Endpoint: GET /api/v1/trades/stocks/{symbol}
     *
     * @param symbol the stock symbol
     * @return ResponseEntity with list of trades for the symbol
     */
    @GetMapping("/trades/stocks/{symbol}")
    @Operation(
            summary = "Get trades by symbol",
            description = "Retrieves all trades for a specific stock symbol"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trades retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    public ResponseEntity<?> getTradesBySymbol(
            @Parameter(description = "Stock symbol (e.g., AAPL, MSFT)", required = true)
            @PathVariable String symbol) {
        log.info("Fetching trades for symbol: {}", symbol);

        List<Trade> trades = tradeService.getTradesBySymbol(symbol);
        List<TradeResponse> responses = trades.stream()
                .map(TradeResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Get stock price aggregation (price statistics)
     * Endpoint: GET /api/v1/stocks/{symbol}/price
     *
     * @param symbol the stock symbol
     * @return ResponseEntity with stock price aggregation
     */
    @GetMapping("/stocks/{symbol}/price")
    @Operation(
            summary = "Get stock price statistics",
            description = "Retrieves price aggregation statistics (average, high, low, total value) for a symbol"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Price statistics retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    public ResponseEntity<?> getStockPrice(
            @Parameter(description = "Stock symbol", required = true)
            @PathVariable String symbol) {
        log.info("Fetching price aggregation for symbol: {}", symbol);

        TradeService.StockAggregation aggregation = tradeService.getStockAggregationBySymbol(symbol);
        StockAggregationResponse response = StockAggregationResponse.fromServiceModel(aggregation);
        return ResponseEntity.ok(response);
    }

    /**
     * Get stock price aggregation by symbol and user
     * Endpoint: GET /api/v1/stocks/{symbol}/price/users/{userId}
     *
     * @param symbol the stock symbol
     * @param userId the user ID
     * @return ResponseEntity with stock aggregation for user
     */
    @GetMapping("/stocks/{symbol}/price/users/{userId}")
    public ResponseEntity<?> getStockPriceByUser(
            @PathVariable String symbol,
            @PathVariable String userId) {
        log.info("Fetching price aggregation for symbol: {} and user: {}", symbol, userId);

        TradeService.StockAggregation aggregation = tradeService.getStockAggregationBySymbolAndUser(symbol, userId);
        StockAggregationResponse response = StockAggregationResponse.fromServiceModel(aggregation);
        return ResponseEntity.ok(response);
    }

    /**
     * Get user trade aggregation (portfolio overview)
     * Endpoint: GET /api/v1/users/{userId}/portfolio
     *
     * @param userId the user ID
     * @return ResponseEntity with user trade aggregation
     */
    @GetMapping("/users/{userId}/portfolio")
    @Operation(
            summary = "Get user portfolio",
            description = "Retrieves portfolio overview including total trades, invested, realized, and unique symbols"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Portfolio retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    public ResponseEntity<?> getUserPortfolio(
            @Parameter(description = "User ID", required = true)
            @PathVariable String userId) {
        log.info("Fetching portfolio for user: {}", userId);

        TradeService.UserTradeAggregation aggregation = tradeService.getUserTradeAggregation(userId);
        UserTradeAggregationResponse response = UserTradeAggregationResponse.fromServiceModel(aggregation);
        return ResponseEntity.ok(response);
    }

    /**
     * Error response DTO
     */
    public static class ErrorResponse {
        public String status;
        public String message;

        public ErrorResponse(String status, String message) {
            this.status = status;
            this.message = message;
        }
    }
}
