package com.backendapi.stocktradeapp.exception;

/**
 * Exception thrown when a trade request is invalid
 */
public class InvalidTradeException extends RuntimeException {
    public InvalidTradeException(String message) {
        super(message);
    }

    public InvalidTradeException(String message, Throwable cause) {
        super(message, cause);
    }
}
