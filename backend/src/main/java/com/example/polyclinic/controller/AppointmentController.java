package com.example.polyclinic.controller;

import com.example.polyclinic.model.Appointment;
import com.example.polyclinic.repository.AppointmentRepository;
import com.example.polyclinic.service.PlPgSqlService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final PlPgSqlService plPgSqlService;

    public AppointmentController(AppointmentRepository appointmentRepository, PlPgSqlService plPgSqlService) {
        this.appointmentRepository = appointmentRepository;
        this.plPgSqlService = plPgSqlService;
    }

    @GetMapping
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> bookAppointment(@RequestBody Map<String, Object> request) {
        try {
            Long patientId = Long.valueOf(request.get("patientId").toString());
            Long slotId = Long.valueOf(request.get("slotId").toString());
            String bookingType = request.get("bookingType").toString();
            Long actorUserId = Long.valueOf(request.get("actorUserId").toString());
            Long careActionId = request.get("careActionId") != null ? Long.valueOf(request.get("careActionId").toString()) : null;
            Boolean held = request.get("held") != null && Boolean.parseBoolean(request.get("held").toString());

            Long appointmentId = plPgSqlService.bookAppointment(patientId, slotId, bookingType, actorUserId, careActionId, held);
            
            return ResponseEntity.ok(Map.of("success", true, "appointmentId", appointmentId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/patient/{patientId}")
    public List<Appointment> getPatientAppointments(@PathVariable Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long id) {
        try {
            plPgSqlService.cancelAppointment(id);
            return ResponseEntity.ok(Map.of("success", true, "cancelledAppointmentId", id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeAppointment(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            Long episodeId = Long.valueOf(request.get("episodeId").toString());
            Long doctorId = Long.valueOf(request.get("doctorId").toString());
            String complaints = request.get("complaints").toString();
            String examination = request.get("examination").toString();
            String diagnosis = request.get("diagnosis").toString();
            String recommendations = request.get("recommendations").toString();

            plPgSqlService.completeAppointment(id, episodeId, doctorId, complaints, examination, diagnosis, recommendations);
            return ResponseEntity.ok(Map.of("success", true, "completedAppointmentId", id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/move")
    public ResponseEntity<?> moveAppointment(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            Long newSlotId = Long.valueOf(request.get("slotId").toString());
            Long actorUserId = Long.valueOf(request.get("actorUserId").toString());
            Long newAppointmentId = plPgSqlService.moveAppointment(id, newSlotId, actorUserId);
            return ResponseEntity.ok(Map.of("success", true, "newAppointmentId", newAppointmentId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/notes/{noteId}/addendum")
    public ResponseEntity<?> addNoteAddendum(@PathVariable Long noteId, @RequestBody Map<String, Object> request) {
        try {
            Long doctorId = Long.valueOf(request.get("doctorId").toString());
            String content = request.get("content").toString();
            plPgSqlService.addNoteAddendum(noteId, doctorId, content);
            return ResponseEntity.ok(Map.of("success", true, "message", "Дополнение успешно добавлено"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
