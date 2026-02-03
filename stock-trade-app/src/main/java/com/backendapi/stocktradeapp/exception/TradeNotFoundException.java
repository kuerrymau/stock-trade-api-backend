package com.backendapi.stocktradeapp.exception;

/**
 * Exception thrown when a trade is not found
 */
public class TradeNotFoundException extends RuntimeException {
    public TradeNotFoundException(Long id) {
        super("Trade not found with ID: " + id);
    }

    public TradeNotFoundException(String message) {
        super(message);
    }
}
