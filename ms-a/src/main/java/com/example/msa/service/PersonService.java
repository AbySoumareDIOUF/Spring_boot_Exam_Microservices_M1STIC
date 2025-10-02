package com.example.msa.service;

import com.example.avro.PersonEvent;
import com.example.msa.model.Person;
import com.example.msa.model.Status;
import com.example.msa.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${topics.person-created}")
    private String personCreatedTopic;

    @Transactional
    public Person createPerson(Person person) {
        // Statut initial: EN_ATTENTE
        person.setStatus(Status.EN_ATTENTE);
        Person savedPerson = personRepository.save(person);

        // Publier l'événement Kafka - Utiliser directement les String
        PersonEvent personEvent = PersonEvent.newBuilder()
                .setId(savedPerson.getId().toString())
                .setFirstName(savedPerson.getFirstName())
                .setLastName(savedPerson.getLastName())
                .setAddress(savedPerson.getAddress())
                .setBirthDate(savedPerson.getBirthDate().format(DateTimeFormatter.ISO_LOCAL_DATE))
                .setPhone(savedPerson.getPhone())
                .build();

        kafkaTemplate.send(personCreatedTopic, savedPerson.getId().toString(), personEvent);

        return savedPerson;
    }

    public Person getPersonById(Long id) {
        return personRepository.findById(id).orElse(null);
    }

    public Integer getAgeByPersonId(Long personId) {
        return personRepository.findById(personId)
                .map(Person::getAge)
                .orElse(null);
    }

    @Transactional
    public void updatePersonAgeAndStatus(Long personId, Integer age, Status status) {
        personRepository.findById(personId).ifPresent(person -> {
            person.setAge(age);
            person.setStatus(status);
            personRepository.save(person);
        });
    }
}