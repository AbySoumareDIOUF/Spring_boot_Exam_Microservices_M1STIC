package com.example.msa.consumer;

import com.example.avro.AgeCalculationResult;
import com.example.msa.model.Status;
import com.example.msa.service.PersonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AgeCalculationResultConsumer {

    private final PersonService personService;

    @KafkaListener(
            topics = "${topics.age-calculation-result}",
            groupId = "ms-a-group"
    )
    public void consume(AgeCalculationResult result) {
        log.info("Received age calculation result for person {}: age={}, status={}",
                result.getPersonId(), result.getAge(), result.getStatus());

        // Conversion explicite de CharSequence en String
        Long personId = Long.parseLong(result.getPersonId().toString());
        Status status = Status.valueOf(result.getStatus().toString());

        personService.updatePersonAgeAndStatus(personId, result.getAge(), status);
    }
}