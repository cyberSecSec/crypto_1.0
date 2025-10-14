package com.kgt.crypto.binance;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/binance")
@Tag(name = "Binance")
@RequiredArgsConstructor
public class BinanceController {

    private final BinanceService binanceService;

    @PostMapping("/average")
    @Operation(summary = "Calculate and send average buy price for a given symbol")
    public ResponseEntity<Void> sendAveragePrice(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE))
            @RequestBody String symbol) {
        // Trim and uppercase the symbol
        String normalizedSymbol = symbol.trim().toUpperCase();

        binanceService.sendAverageBuyPrice(normalizedSymbol);

        return ResponseEntity.noContent().build();
    }
}
