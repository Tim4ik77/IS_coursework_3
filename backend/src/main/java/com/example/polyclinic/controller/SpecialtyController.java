package com.example.polyclinic.controller;

import com.example.polyclinic.model.Specialty;
import com.example.polyclinic.repository.SpecialtyRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/specialties")
@CrossOrigin(origins = "*")
public class SpecialtyController {

    private final SpecialtyRepository specialtyRepository;

    public SpecialtyController(SpecialtyRepository specialtyRepository) {
        this.specialtyRepository = specialtyRepository;
    }

    @GetMapping
    public List<Specialty> getAllSpecialties() {
        return specialtyRepository.findAll();
    }

    @GetMapping("/self-booking")
    public List<Specialty> getSelfBookingSpecialties() {
        return specialtyRepository.findBySelfBookingAllowedTrue();
    }
}
