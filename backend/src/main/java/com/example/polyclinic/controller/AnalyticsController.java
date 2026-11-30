package com.example.polyclinic.controller;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    @PersistenceContext
    private EntityManager entityManager;

    @GetMapping("/doctors")
    public List<?> getDoctorStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM clinic.doctor_statistics(:from, :to)"
        );
        query.setParameter("from", from);
        query.setParameter("to", to);
        return query.getResultList();
    }
}
