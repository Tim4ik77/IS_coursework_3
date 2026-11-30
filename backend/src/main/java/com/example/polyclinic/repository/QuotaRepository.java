package com.example.polyclinic.repository;

import com.example.polyclinic.model.Quota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface QuotaRepository extends JpaRepository<Quota, Long> {
    List<Quota> findByDoctorIdAndQuotaDate(Long doctorId, LocalDate quotaDate);
}
