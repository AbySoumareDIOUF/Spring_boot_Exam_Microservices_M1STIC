package com.example.msb.service;

import com.example.avro.AgeCalculationResult;
import com.example.avro.PersonEvent;
import com.example.msb.model.AgeCalculation;
import com.example.msb.repository.AgeCalculationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgeCalculationService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final AgeCalculationRepository ageCalculationRepository;

    @Value("${topics.age-calculation-result}")
    private String ageCalculationResultTopic;

    @Transactional
    public void calculateAge(PersonEvent personEvent) {
        log.info("Calculating age for person: {}", personEvent.getId());
        String personId = personEvent.getId().toString();
        AgeCalculation ageCalculation;

        try {
            String birthDateStr = personEvent.getBirthDate().toString();
            LocalDate birthDate = LocalDate.parse(birthDateStr, DateTimeFormatter.ISO_LOCAL_DATE);
            int age = Period.between(birthDate, LocalDate.now()).getYears();
            String status = (age >= 0 && age <= 150) ? "TERMINE" : "ECHEC";

            ageCalculation = new AgeCalculation(personId, age, status);

        } catch (Exception e) {
            log.error("Error calculating age for person {}", personId, e);
            ageCalculation = new AgeCalculation(personId, -1, "ECHEC");
        }

        // Sauvegarder le résultat dans la base de données de MS-B
        ageCalculationRepository.save(ageCalculation);
        log.info("Saved age calculation for person {}: age={}, status={}",
                ageCalculation.getPersonId(), ageCalculation.getAge(), ageCalculation.getStatus());

        // Construire et envoyer l'événement de résultat
        AgeCalculationResult result = AgeCalculationResult.newBuilder()
                .setPersonId(ageCalculation.getPersonId())
                .setAge(ageCalculation.getAge())
                .setStatus(ageCalculation.getStatus())
                .build();

        kafkaTemplate.send(ageCalculationResultTopic, personId, result);
        log.info("Age calculation result sent for person {}: age={}, status={}",
                result.getPersonId(), result.getAge(), result.getStatus());
    }

    public Optional<AgeCalculation> getAgeByPersonId(String personId) {
        return ageCalculationRepository.findById(personId);
    }
}