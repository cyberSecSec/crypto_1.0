package com.kgt.crypto.binance;

import com.binance.connector.client.SpotClient;
import com.kgt.crypto.telegram.TelegramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public class BinanceService {

    private final SpotClient client;
    private final TelegramService telegramService;
    private final BinanceTimeSync timeSync;

    public void sendAverageBuyPrice(String symbol) {
        try {
            // Ensure server time is synced before calling Binance
            timeSync.syncServerTime();

            log.info("Fetching trades for symbol: {}", symbol);

            // Build mutable parameter map (LinkedHashMap to prevent UnsupportedOperationException)
            Map<String, Object> parameters = new LinkedHashMap<>();
            parameters.put("symbol", symbol);
            parameters.put("timestamp", timeSync.getCorrectedTimestamp());
            parameters.put("recvWindow", 60000); // 60 seconds tolerance for timestamp

            // Call Binance API myTrades endpoint
            String response = client.createTrade().myTrades(parameters);
            log.debug("Binance API response: {}", response);

            // Parse JSON response
            JSONArray trades = new JSONArray(response);

            if (trades.isEmpty()) {
                String msg = "📊 No trades found for " + symbol;
                telegramService.sendMessage(msg);
                log.info(msg);
                return;
            }

            // Calculate average buy price and sell price
            BigDecimal totalBuyCost = BigDecimal.ZERO;
            BigDecimal totalBuyQty = BigDecimal.ZERO;
            BigDecimal totalSellCost = BigDecimal.ZERO;
            BigDecimal totalSellQty = BigDecimal.ZERO;

            for (int i = 0; i < trades.length(); i++) {
                JSONObject trade = trades.getJSONObject(i);
                boolean isBuyer = trade.getBoolean("isBuyer");
                BigDecimal price = new BigDecimal(trade.getString("price"));
                BigDecimal qty = new BigDecimal(trade.getString("qty"));

                // Separate buy and sell trades
                if (isBuyer) {
                    totalBuyCost = totalBuyCost.add(price.multiply(qty));
                    totalBuyQty = totalBuyQty.add(qty);
                } else {
                    totalSellCost = totalSellCost.add(price.multiply(qty));
                    totalSellQty = totalSellQty.add(qty);
                }
            }

            // Build message with available averages
            StringBuilder messageBuilder = new StringBuilder();
            boolean hasBuyTrades = totalBuyQty.compareTo(BigDecimal.ZERO) > 0;
            boolean hasSellTrades = totalSellQty.compareTo(BigDecimal.ZERO) > 0;

            if (!hasBuyTrades && !hasSellTrades) {
                String msg = "📊 No buy or sell trades found for " + symbol;
                telegramService.sendMessage(msg);
                log.info(msg);
                return;
            }

            if (hasBuyTrades) {
                // Calculate average buy price with proper rounding (scale 8, HALF_UP)
                BigDecimal avgBuyPrice = totalBuyCost.divide(totalBuyQty, 8, RoundingMode.HALF_UP);
                messageBuilder.append(String.format("📊 Average buy price for %s = %s USDT",
                        symbol, avgBuyPrice.toPlainString()));
                log.info("Average buy price calculated for {}: {}", symbol, avgBuyPrice);
            } else {
                messageBuilder.append(String.format("📊 No buy trades found for %s", symbol));
            }

            if (hasSellTrades) {
                // Calculate average sell price with proper rounding (scale 8, HALF_UP)
                BigDecimal avgSellPrice = totalSellCost.divide(totalSellQty, 8, RoundingMode.HALF_UP);
                if (!messageBuilder.isEmpty()) {
                    messageBuilder.append("\n");
                }
                messageBuilder.append(String.format("📈 Average sell price for %s = %s USDT",
                        symbol, avgSellPrice.toPlainString()));
                log.info("Average sell price calculated for {}: {}", symbol, avgSellPrice);
            } else {
                if (!messageBuilder.isEmpty()) {
                    messageBuilder.append("\n");
                }
                messageBuilder.append(String.format("📈 No sell trades found for %s", symbol));
            }

            // Send combined message
            String msg = messageBuilder.toString();
            telegramService.sendMessage(msg);
            log.info("Average prices calculated and sent for {}", symbol);

        } catch (Exception e) {
            log.error("Error fetching Binance trades for symbol: {}", symbol, e);

            // Check if error is timestamp-related (code -1021)
            String errorMessage = e.getMessage();
            if (errorMessage != null && errorMessage.contains("-1021")) {
                // Re-sync time and notify
                timeSync.syncServerTime();
                String errorMsg = "❌ Error fetching Binance trades: code -1021 (Timestamp out of range). Re-synced server time.";
                telegramService.sendMessage(errorMsg);
            } else {
                // For all other errors, send formatted error message
                String errorMsg = "❌ Error fetching Binance trades: " + errorMessage;
                telegramService.sendMessage(errorMsg);
            }
            throw new RuntimeException("Failed to calculate average buy price", e);
        }
    }
}
