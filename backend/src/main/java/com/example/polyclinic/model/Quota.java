package com.example.polyclinic.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "quotas", schema = "clinic")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Quota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "doctor_id", nullable = false)
    private Long doctorId;

    @Column(name = "quota_date", nullable = false)
    private LocalDate quotaDate;

    @Column(name = "appointment_type", nullable = false)
    private String appointmentType;

    @Column(name = "limit_count", nullable = false)
    private Integer limitCount;

    @Column(name = "used_count", nullable = false)
    private Integer usedCount = 0;
}
