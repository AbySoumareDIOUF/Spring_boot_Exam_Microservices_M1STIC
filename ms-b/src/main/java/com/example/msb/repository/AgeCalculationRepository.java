package com.example.msb.repository;

import com.example.msb.model.AgeCalculation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgeCalculationRepository extends JpaRepository<AgeCalculation, String> {
}
