package com.kgt.crypto.configuration;

import com.kgt.crypto.repository.PersonRepository;
import com.kgt.crypto.service.PersonService;
import com.kgt.crypto.telegram.TelegramService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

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

}


