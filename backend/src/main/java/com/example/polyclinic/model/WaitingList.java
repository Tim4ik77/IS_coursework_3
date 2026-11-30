package com.example.polyclinic.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "waiting_list", schema = "clinic")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WaitingList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "doctor_id", nullable = false)
    private Long doctorId;

    @Column(name = "preferred_time_start")
    private LocalDateTime preferredTimeStart;

    @Column(name = "preferred_time_end")
    private LocalDateTime preferredTimeEnd;

    @Column(name = "status", nullable = false)
    private String status = "Ожидает";
}
