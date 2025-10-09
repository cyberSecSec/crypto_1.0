package com.kgt.crypto.exception;

import com.kgt.crypto.telegram.TelegramService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final TelegramService telegramService;

    public GlobalExceptionHandler(TelegramService telegramService) {
        this.telegramService = telegramService;
    }

    @ExceptionHandler({Exception.class, Error.class})
    public ResponseEntity<Map<String, Object>> handleAll(Throwable ex, WebRequest request) {
        log.error("Unhandled exception", ex);

        // Extract request path
        String path = "N/A";
        if (request instanceof ServletWebRequest swr) {
            path = swr.getRequest().getRequestURI();
        }

        // Extract first 5 lines of stack trace
        String stack = Arrays.stream(ex.getStackTrace())
                .limit(5)
                .map(StackTraceElement::toString)
                .collect(Collectors.joining("\n"));

        // Build Telegram message
        String msg = String.format(
                "❌ Exception in Application\nType: %s\nMessage: %s\nPath: %s\nStack trace:\n%s",
                ex.getClass().getName(),
                ex.getMessage(),
                path,
                stack
        );

        // Send to Telegram
        try {
            telegramService.sendMessage(msg);
        } catch (Exception telegramEx) {
            log.error("Failed to send exception notification to Telegram", telegramEx);
        }

        // Return JSON error response
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "status", "error",
                        "message", "Internal server error",
                        "details", ex.getMessage() != null ? ex.getMessage() : "No details available"
                ));
    }
}
