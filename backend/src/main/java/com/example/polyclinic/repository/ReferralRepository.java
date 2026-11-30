package com.example.polyclinic.repository;

import com.example.polyclinic.model.Referral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferralRepository extends JpaRepository<Referral, Long> {
    List<Referral> findByPatientIdAndIsUsedFalse(Long patientId);
}
