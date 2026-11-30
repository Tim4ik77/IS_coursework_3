package com.example.polyclinic.repository;

import com.example.polyclinic.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByOmsPolicy(String omsPolicy);
    List<Patient> findByLastNameAndFirstNameAndBirthDate(String lastName, String firstName, LocalDate birthDate);
}
