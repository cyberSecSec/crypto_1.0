package com.kgt.crypto.controller;

import com.kgt.crypto.dto.PersonDto;
import com.kgt.crypto.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@Validated
@ResponseBody
@RequestMapping(path = "/api/persons", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Persons", description = "CRUD operations for Person")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @GetMapping
    @Operation(summary = "Get all persons")
    @ApiResponse(responseCode = "200", description = "List of persons",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PersonDto.class)))
    public ResponseEntity<List<PersonDto>> getAll() {
        return ResponseEntity.ok(personService.getPersons());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get person by id")
    @ApiResponse(responseCode = "200", description = "Person found",
            content = @Content(schema = @Schema(implementation = PersonDto.class)))
    @ApiResponse(responseCode = "404", description = "Person not found")
    public ResponseEntity<PersonDto> getById(@PathVariable("id") long id) {
        return ResponseEntity.ok(personService.getPersonById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create person")
    @ApiResponse(responseCode = "201", description = "Person created",
            content = @Content(schema = @Schema(implementation = PersonDto.class)))
    public ResponseEntity<PersonDto> create(@RequestBody PersonDto createRequest) {
        PersonDto created = personService.createPerson(createRequest);
        return ResponseEntity.created(URI.create("/api/persons/" + created.getId())).body(created);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Edit person by id")
    @ApiResponse(responseCode = "200", description = "Person updated",
            content = @Content(schema = @Schema(implementation = PersonDto.class)))
    @ApiResponse(responseCode = "404", description = "Person not found")
    public ResponseEntity<PersonDto> edit(@PathVariable("id") long id, @RequestBody PersonDto updateRequest) {
        return ResponseEntity.ok(personService.editPersonById(id, updateRequest));
    }

    @DeleteMapping(path = "/{id}")
    @Operation(summary = "Delete person by id")
    @ApiResponse(responseCode = "204", description = "Person deleted")
    @ApiResponse(responseCode = "404", description = "Person not found")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        personService.deletePersonById(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}


