package com.example.polyclinic.controller;

import com.example.polyclinic.model.Referral;
import com.example.polyclinic.repository.ReferralRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/referrals")
@CrossOrigin(origins = "*")
public class ReferralController {

    private final ReferralRepository referralRepository;

    public ReferralController(ReferralRepository referralRepository) {
        this.referralRepository = referralRepository;
    }

    @PostMapping
    public Referral createReferral(@RequestBody Referral referral) {
        return referralRepository.save(referral);
    }

    @GetMapping("/patient/{patientId}/active")
    public List<Referral> getActiveReferrals(@PathVariable Long patientId) {
        return referralRepository.findByPatientIdAndIsUsedFalse(patientId);
    }
}
