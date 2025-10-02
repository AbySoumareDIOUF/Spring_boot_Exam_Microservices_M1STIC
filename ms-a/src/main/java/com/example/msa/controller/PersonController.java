package com.example.msa.controller;

import com.example.msa.model.Person;
import com.example.msa.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/persons")
@RequiredArgsConstructor
@Tag(name = "Person Management", description = "APIs for managing persons")
public class PersonController {

    private final PersonService personService;

    @Operation(summary = "Create a new person")
    @PostMapping
    public ResponseEntity<Person> createPerson(@RequestBody Person person) {
        Person savedPerson = personService.createPerson(person);
        return ResponseEntity.ok(savedPerson);
    }

    @Operation(summary = "Get person by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Person> getPerson(@PathVariable Long id) {
        Person person = personService.getPersonById(id);
        if (person == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(person);
    }

    @Operation(summary = "Get age of a person")
    @GetMapping("/{id}/age")
    public ResponseEntity<Integer> getAge(@PathVariable Long id) {
        Integer age = personService.getAgeByPersonId(id);
        if (age == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(age);
    }
}