package com.kgt.crypto.dto;

import com.kgt.crypto.entity.Person;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonDto {
    private Long id;
    private String name;

    public static PersonDto fromEntity(Person person) {
        if (person == null) {
            return null;
        }
        return PersonDto.builder()
                .id(person.getId())
                .name(person.getName())
                .build();
    }

    public Person toEntity() {
        return Person.builder()
                .id(this.id)
                .name(this.name)
                .build();
    }
}


