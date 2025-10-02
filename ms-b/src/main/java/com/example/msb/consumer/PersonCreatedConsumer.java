package com.example.msb.consumer;

import com.example.avro.PersonEvent;
import com.example.msb.service.AgeCalculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PersonCreatedConsumer {

    private final AgeCalculationService ageCalculationService;

    @KafkaListener(topics = "${topics.person-created}")
    public void consume(PersonEvent personEvent) {
        log.info("Received person created event: {}", personEvent.getId());
        ageCalculationService.calculateAge(personEvent);
    }
}