package com.example.polyclinic.controller;

import com.example.polyclinic.model.Quota;
import com.example.polyclinic.repository.QuotaRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/quotas")
@CrossOrigin(origins = "*")
public class QuotaController {

    private final QuotaRepository quotaRepository;

    public QuotaController(QuotaRepository quotaRepository) {
        this.quotaRepository = quotaRepository;
    }

    @GetMapping("/doctor/{doctorId}")
    public List<Quota> getDoctorQuotas(@PathVariable Long doctorId, @RequestParam LocalDate date) {
        return quotaRepository.findByDoctorIdAndQuotaDate(doctorId, date);
    }

    @PostMapping
    public Quota createOrUpdateQuota(@RequestBody Quota quota) {
        return quotaRepository.save(quota);
    }
}
