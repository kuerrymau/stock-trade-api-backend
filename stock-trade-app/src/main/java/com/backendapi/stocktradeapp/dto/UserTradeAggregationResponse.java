package com.backendapi.stocktradeapp.dto;

import com.backendapi.stocktradeapp.service.TradeService;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO for user trade aggregation (portfolio overview)
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserTradeAggregationResponse {

    @JsonProperty("user_id")
    private String userId;
    @JsonProperty("total_trades")
    private long totalTrades;
    @JsonProperty("total_invested")
    private BigDecimal totalInvested;
    @JsonProperty("total_realized")
    private BigDecimal totalRealized;
    @JsonProperty("unique_symbols")
    private int uniqueSymbols;

    /**
     * Calculate the portfolio balance (invested - realized)
     */
    @JsonProperty("portfolio_balance")
    public BigDecimal getPortfolioBalance() {
        if (totalInvested != null && totalRealized != null) {
            return totalInvested.subtract(totalRealized);
        }
        return BigDecimal.ZERO;
    }

    /**
     * Convert from service model to response DTO
     */
    public static UserTradeAggregationResponse fromServiceModel(TradeService.UserTradeAggregation aggregation) {
        return new UserTradeAggregationResponse(
                aggregation.userId,
                aggregation.totalTrades,
                aggregation.totalInvested,
                aggregation.totalRealized,
                aggregation.uniqueSymbols
        );
    }
}
