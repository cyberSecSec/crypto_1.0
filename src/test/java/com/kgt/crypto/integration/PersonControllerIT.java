package com.kgt.crypto.integration;

import com.kgt.crypto.AbstractIT;
import com.kgt.crypto.dto.PersonDto;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PersonControllerIT extends AbstractIT {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate restTemplate;

    static Long createdId;

    private String baseUrl() {
        return "http://localhost:" + port + "/api/persons";
    }

    @Test
    @Order(1)
    void getPersons_initiallyEmpty() {
        ResponseEntity<PersonDto[]> response =
                restTemplate.getForEntity(baseUrl(), PersonDto[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<PersonDto> persons = Arrays.asList(
                response.getBody() == null ? new PersonDto[]{} : response.getBody()
        );
        assertThat(persons).isEmpty();
    }

    @Test
    @Order(2)
    void createPerson_thenGetById() {
        PersonDto request = PersonDto.builder().name("Alice").build();

        ResponseEntity<PersonDto> createResp =
                restTemplate.postForEntity(baseUrl(), request, PersonDto.class);

        assertThat(createResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        PersonDto created = createResp.getBody();
        assertThat(created).isNotNull();
        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Alice");
        createdId = created.getId();

        ResponseEntity<PersonDto> getResp =
                restTemplate.getForEntity(baseUrl() + "/" + createdId, PersonDto.class);

        assertThat(getResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResp.getBody()).isNotNull();
        assertThat(getResp.getBody().getId()).isEqualTo(createdId);
        assertThat(getResp.getBody().getName()).isEqualTo("Alice");
    }

    @Test
    @Order(3)
    void updatePerson_thenListContainsUpdated() {
        PersonDto update = PersonDto.builder().name("Alice Updated").build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<PersonDto> entity = new HttpEntity<>(update, headers);

        ResponseEntity<PersonDto> putResp =
                restTemplate.exchange(baseUrl() + "/" + createdId, HttpMethod.PUT, entity, PersonDto.class);

        assertThat(putResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(putResp.getBody()).isNotNull();
        assertThat(putResp.getBody().getId()).isEqualTo(createdId);
        assertThat(putResp.getBody().getName()).isEqualTo("Alice Updated");

        ResponseEntity<PersonDto[]> listResp =
                restTemplate.getForEntity(baseUrl(), PersonDto[].class);

        assertThat(listResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<PersonDto> persons = Arrays.asList(
                listResp.getBody() == null ? new PersonDto[]{} : listResp.getBody()
        );
        assertThat(persons).hasSize(1);
        assertThat(persons.getFirst().getId()).isEqualTo(createdId);
        assertThat(persons.getFirst().getName()).isEqualTo("Alice Updated");
    }

    @Test
    @Order(4)
    void deletePerson_thenEmptyAgain() {
        restTemplate.delete(baseUrl() + "/" + createdId);

        ResponseEntity<PersonDto[]> response =
                restTemplate.getForEntity(baseUrl(), PersonDto[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<PersonDto> persons = Arrays.asList(
                response.getBody() == null ? new PersonDto[]{} : response.getBody()
        );
        assertThat(persons).isEmpty();
    }
}


