package com.kgt.crypto.telegram;

import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

public class TelegramService {

    private final String token;
    private final long chatId;
    private final WebClient client;

    public TelegramService(String token, long chatId, WebClient.Builder webClientBuilder) {
        this.token = token;
        this.chatId = chatId;
        this.client = webClientBuilder.baseUrl("https://api.telegram.org").build();
    }

    public void sendMessage(String text) {
        String response = client.post()
                .uri("/bot{token}/sendMessage", token)
                .bodyValue(Map.of("chat_id", chatId, "text", text))
                .retrieve()
                .onStatus(HttpStatusCode::isError, r -> r.bodyToMono(String.class)
                        .map(body -> new IllegalStateException("Telegram sendMessage failed: " + body)))
                .bodyToMono(String.class)
                .block();

        System.out.println("Telegram response: " + response);
    }
}
