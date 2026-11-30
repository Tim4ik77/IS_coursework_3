package com.example.polyclinic.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AppointmentBookingRequest {
    @NotNull(message = "ID пациента обязателен")
    private Long patientId;

    @NotNull(message = "ID слота обязателен")
    private Long slotId;

    @NotNull(message = "Тип записи обязателен")
    private String appointmentType;
}
