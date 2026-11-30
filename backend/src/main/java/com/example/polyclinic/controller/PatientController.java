package com.example.polyclinic.controller;

import com.example.polyclinic.model.Patient;
import com.example.polyclinic.repository.PatientRepository;
import com.example.polyclinic.service.PlPgSqlService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "*")
public class PatientController {

    private final PatientRepository patientRepository;
    private final PlPgSqlService plPgSqlService;

    public PatientController(PatientRepository patientRepository, PlPgSqlService plPgSqlService) {
        this.patientRepository = patientRepository;
        this.plPgSqlService = plPgSqlService;
    }

    @GetMapping
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> registerPatient(@RequestBody Map<String, Object> request) {
        try {
            String login = request.get("login").toString();
            String passwordHash = request.get("passwordHash").toString();
            String fullName = request.get("fullName").toString();
            java.time.LocalDate birthDate = java.time.LocalDate.parse(request.get("birthDate").toString());
            String omsNumber = request.get("omsNumber").toString();

            Long patientId = plPgSqlService.registerPatient(login, passwordHash, fullName, birthDate, omsNumber);

            return ResponseEntity.ok(Map.of("success", true, "patientId", patientId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable Long id) {
        return patientRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
