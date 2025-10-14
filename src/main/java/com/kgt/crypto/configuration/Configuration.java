package com.kgt.crypto.configuration;

import com.binance.connector.client.SpotClient;
import com.binance.connector.client.impl.SpotClientImpl;
import com.kgt.crypto.binance.BinanceService;
import com.kgt.crypto.binance.BinanceTimeSync;
import com.kgt.crypto.repository.PersonRepository;
import com.kgt.crypto.service.PersonService;
import com.kgt.crypto.telegram.TelegramService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@org.springframework.context.annotation.Configuration
public class Configuration {

    @Bean
    public PersonService personService(PersonRepository personRepository) {
        return new PersonService(personRepository);
    }

    @Bean
    public TelegramService telegramService(
            @Value("${telegram.bot.token}") String token,
            @Value("${telegram.bot.chatId}") long chatId,
            WebClient.Builder webClientBuilder) {
        return new TelegramService(token, chatId, webClientBuilder);
    }

    @Bean
    public SpotClient binanceClient(
            @Value("${binance.api.key}") String apiKey,
            @Value("${binance.api.secret}") String secretKey,
            @Value("${binance.api.base-url}") String baseUrl) {
        return new SpotClientImpl(apiKey, secretKey, baseUrl);
    }

    @Bean
    public BinanceTimeSync binanceTimeSync(SpotClient binanceClient) {
        BinanceTimeSync timeSync = new BinanceTimeSync(binanceClient);
        // Optional: sync time at startup
        try {
            log.info("Synchronizing time with Binance server at startup...");
            timeSync.syncServerTime();
        } catch (Exception e) {
            log.warn("Failed to synchronize time at startup, will retry on first request", e);
        }
        return timeSync;
    }

    @Bean
    public BinanceService binanceService(
            SpotClient binanceClient,
            TelegramService telegramService,
            BinanceTimeSync binanceTimeSync) {
        return new BinanceService(binanceClient, telegramService, binanceTimeSync);
    }
}


