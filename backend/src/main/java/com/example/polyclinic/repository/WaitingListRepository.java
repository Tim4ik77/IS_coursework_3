package com.example.polyclinic.repository;

import com.example.polyclinic.model.WaitingList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WaitingListRepository extends JpaRepository<WaitingList, Long> {
    List<WaitingList> findByDoctorIdAndStatus(Long doctorId, String status);
    List<WaitingList> findByPatientId(Long patientId);
}
