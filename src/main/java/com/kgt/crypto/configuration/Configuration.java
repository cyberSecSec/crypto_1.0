package com.kgt.crypto.configuration;

import com.kgt.crypto.repository.PersonRepository;
import com.kgt.crypto.service.PersonService;
import org.springframework.context.annotation.Bean;

@org.springframework.context.annotation.Configuration
public class Configuration {

    @Bean
    public PersonService personService(PersonRepository personRepository) {
        return new PersonService(personRepository);
    }

}


