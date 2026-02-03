package com.backendapi.stocktradeapp.dto;

import com.backendapi.stocktradeapp.service.TradeService;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO for stock price aggregation (price statistics)
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockAggregationResponse {

    private String symbol;
    @JsonProperty("trade_count")
    private long tradeCount;
    @JsonProperty("total_value")
    private BigDecimal totalValue;
    @JsonProperty("average_price")
    private BigDecimal averagePrice;
    @JsonProperty("highest_price")
    private BigDecimal highestPrice;
    @JsonProperty("lowest_price")
    private BigDecimal lowestPrice;
    @JsonProperty("total_quantity")
    private int totalQuantity;

    /**
     * Convert from service model to response DTO
     */
    public static StockAggregationResponse fromServiceModel(TradeService.StockAggregation aggregation) {
        return new StockAggregationResponse(
                aggregation.symbol,
                aggregation.tradeCount,
                aggregation.totalValue,
                aggregation.averagePrice,
                aggregation.highestPrice,
                aggregation.lowestPrice,
                aggregation.totalQuantity
        );
    }
}
