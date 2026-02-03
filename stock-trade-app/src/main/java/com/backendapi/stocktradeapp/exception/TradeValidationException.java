package com.backendapi.stocktradeapp.exception;

/**
 * Exception thrown when trade validation fails
 */
public class TradeValidationException extends RuntimeException {
    public TradeValidationException(String message) {
        super(message);
    }

    public TradeValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
