package com.example.polyclinic.controller;

import com.example.polyclinic.model.WaitingList;
import com.example.polyclinic.repository.WaitingListRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/waiting-list")
@CrossOrigin(origins = "*")
public class WaitingListController {

    private final WaitingListRepository waitingListRepository;
    private final com.example.polyclinic.service.PlPgSqlService plPgSqlService;

    public WaitingListController(WaitingListRepository waitingListRepository,
                                 com.example.polyclinic.service.PlPgSqlService plPgSqlService) {
        this.waitingListRepository = waitingListRepository;
        this.plPgSqlService = plPgSqlService;
    }

    @PostMapping("/offer-slot")
    public ResponseEntity<?> offerSlot(@RequestBody java.util.Map<String, Object> request) {
        try {
            Long slotId = Long.valueOf(request.get("slotId").toString());
            Long actorUserId = Long.valueOf(request.get("actorUserId").toString());
            Long holdId = plPgSqlService.offerSlot(slotId, actorUserId);
            return ResponseEntity.ok(java.util.Map.of("success", true, "holdId", holdId != null ? holdId : 0));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/confirm-hold")
    public ResponseEntity<?> confirmHold(@RequestBody java.util.Map<String, Object> request) {
        try {
            Long holdId = Long.valueOf(request.get("holdId").toString());
            Long patientId = Long.valueOf(request.get("patientId").toString());
            Long appointmentId = plPgSqlService.confirmHold(holdId, patientId);
            return ResponseEntity.ok(java.util.Map.of("success", true, "appointmentId", appointmentId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/decline-hold")
    public ResponseEntity<?> declineHold(@RequestBody java.util.Map<String, Object> request) {
        try {
            Long holdId = Long.valueOf(request.get("holdId").toString());
            Long patientId = Long.valueOf(request.get("patientId").toString());
            plPgSqlService.declineHold(holdId, patientId);
            return ResponseEntity.ok(java.util.Map.of("success", true, "message", "Резерв отклонен, слот освобожден"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @PostMapping
    public WaitingList addToWaitingList(@RequestBody WaitingList entry) {
        return waitingListRepository.save(entry);
    }

    @GetMapping("/doctor/{doctorId}")
    public List<WaitingList> getDoctorQueue(@PathVariable Long doctorId) {
        return waitingListRepository.findByDoctorIdAndStatus(doctorId, "Ожидает");
    }

    @GetMapping("/patient/{patientId}")
    public List<WaitingList> getPatientQueue(@PathVariable Long patientId) {
        return waitingListRepository.findByPatientId(patientId);
    }
}
