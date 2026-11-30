package com.example.polyclinic.repository;

import com.example.polyclinic.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientId(Long patientId);

    @org.springframework.data.jpa.repository.Query(
        value = "SELECT clinic.book_appointment(:patientId, :slotId, :bookingType, :actorUserId, :careActionId, :held)",
        nativeQuery = true
    )
    Long bookAppointmentNative(
        @org.springframework.data.repository.query.Param("patientId") Long patientId,
        @org.springframework.data.repository.query.Param("slotId") Long slotId,
        @org.springframework.data.repository.query.Param("bookingType") String bookingType,
        @org.springframework.data.repository.query.Param("actorUserId") Long actorUserId,
        @org.springframework.data.repository.query.Param("careActionId") Long careActionId,
        @org.springframework.data.repository.query.Param("held") Boolean held
    );
}
