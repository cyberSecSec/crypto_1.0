package com.kgt.crypto.service;

import com.kgt.crypto.dto.PersonDto;
import com.kgt.crypto.entity.Person;
import com.kgt.crypto.repository.PersonRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

public class PersonService {

    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public List<PersonDto> getPersons() {
        return personRepository.findAll()
                .stream()
                .map(PersonDto::fromEntity)
                .collect(Collectors.toList());
    }

    public PersonDto getPersonById(long id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Person not found: " + id));
        return PersonDto.fromEntity(person);
    }

    public void deletePersonById(long id) {
        if (!personRepository.existsById(id)) {
            throw new NoSuchElementException("Person not found: " + id);
        }
        personRepository.deleteById(id);
    }

    public PersonDto editPersonById(long id, PersonDto updated) {
        Person existing = personRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Person not found: " + id));
        existing.setName(updated.getName());
        Person saved = personRepository.save(existing);
        return PersonDto.fromEntity(saved);
    }

    public PersonDto createPerson(PersonDto personDto) {
        Person toSave = new Person();
        toSave.setName(personDto.getName());
        Person saved = personRepository.save(toSave);
        return PersonDto.fromEntity(saved);
    }
}


