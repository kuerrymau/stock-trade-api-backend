package com.backendapi.stocktradeapp.exception;

/**
 * Exception thrown when a duplicate trade is detected
 */
public class DuplicateTradeException extends RuntimeException {
    public DuplicateTradeException(String symbol, String userId) {
        super("Duplicate trade detected. A similar trade was recently created for symbol: " + symbol + " and user: " + userId);
    }

    public DuplicateTradeException(String message) {
        super(message);
    }
}
